"""Biên dịch từng ví dụ độc lập và kiểm thử giao thức/biên quan trọng. Python stdlib + JDK17+."""
from pathlib import Path
import subprocess, socket, struct, time, contextlib, tempfile, urllib.request, hashlib, sys
R=Path(__file__).resolve().parents[1]
BUILD=R/'build'; BUILD.mkdir(exist_ok=True)
COMMON=list((R/'03_ham_xu_ly_dung_chung').glob('*.java'))+[R/'05_he_thong_MVC/03_hang_doi_worker_jobId/JobService.java']
outputs={}
def run(cmd,**kwargs):
    result=subprocess.run([str(x) for x in cmd],capture_output=True,text=True,encoding='utf-8',errors='replace',timeout=60,**kwargs)
    if result.returncode: raise AssertionError(result.stdout+'\n'+result.stderr)
    return result.stdout
def compile_all():
    dirs=sorted({p.parent for p in R.rglob('*.java') if 'build' not in p.parts and 'web-servlet' not in p.parts})
    for directory in dirs:
        key=directory.relative_to(R).as_posix(); out=BUILD/key.replace('/','_'); out.mkdir(exist_ok=True)
        local_sources=list(directory.glob('*.java'))
        local_names={p.name for p in local_sources}
        sources=sorted(set([p for p in COMMON if p.name not in local_names]+local_sources))
        run(['javac','-encoding','UTF-8','--release','17','-d',out,*sources]); outputs[key]=out
    print(f'PASS: compile {len(dirs)} source groups',flush=True)
@contextlib.contextmanager
def server(example,port,*args,udp=False):
    # Không dừng hoặc chiếm một server của người dùng đã chạy sẵn.
    probe=socket.socket(socket.AF_INET,socket.SOCK_DGRAM if udp else socket.SOCK_STREAM)
    try: probe.bind(('127.0.0.1',port))
    finally: probe.close()
    log=(BUILD/'server-test.log').open('w',encoding='utf-8')
    proc=subprocess.Popen(['java','-cp',str(outputs[example]),'Server',*map(str,args)],stdout=log,stderr=log,cwd=R)
    try:
        if udp: time.sleep(.35)
        else:
            for _ in range(80):
                if proc.poll() is not None: raise AssertionError('Server exited: '+(BUILD/'server-test.log').read_text(encoding='utf-8'))
                try:
                    with socket.create_connection(('127.0.0.1',port),timeout=.1): break
                except OSError: time.sleep(.05)
            else: raise AssertionError('Server did not listen')
        if proc.poll() is not None: raise AssertionError('UDP server exited')
        yield proc
    finally:
        proc.terminate()
        try: proc.wait(timeout=5)
        except subprocess.TimeoutExpired: proc.kill(); proc.wait()
        log.close()
def exact(s,n):
    data=b''
    while len(data)<n:
        part=s.recv(n-len(data))
        if not part: raise AssertionError('Unexpected EOF')
        data+=part
    return data
def write_utf(s,text):
    data=text.encode('utf-8'); s.sendall(struct.pack('>H',len(data))+data)
def read_utf(s): return exact(s,struct.unpack('>H',exact(s,2))[0]).decode('utf-8')
def tcp_request(text):
    with socket.create_connection(('127.0.0.1',5000),timeout=3) as s:
        write_utf(s,text); return read_utf(s)
def helper_tests():
    source=BUILD/'HelperChecks.java'
    source.write_text('''
import java.util.*;
public class HelperChecks {
 static void check(boolean b){if(!b)throw new AssertionError();}
 public static void main(String[] a)throws Exception {
  check(NgayThang.congBayNgay("25/11/2021").equals("02/12/2021"));
  check(NgayThang.congBayNgay("25/02/2024").equals("03/03/2024"));
  try { NgayThang.parse("31/02/2024");throw new AssertionError(); } catch(RuntimeException ok){}
  check(NgayThang.ngayTuyetVoi("23/11/2027").equals("Day la 1 ngay tuyet voi"));
  check(!SoNguyenTo.isPrime(1)&&SoNguyenTo.isPrime(2)&&!SoNguyenTo.isPrime(49));
  check(UCLN.gcd(14,9)==1);
  for(int n=2;n<=120;n++) {
   boolean hasRoot=false;
   for(int m=0;m<n;m++) {
    Set<Long> seen=new HashSet<>();long v=1;boolean expected=true;
    for(int i=0;i<SoNguyenTo.phi(n);i++){v=v*m%n;if(!seen.add(v)){expected=false;break;}}
    check(LuyThuaModulo.valid(m,n)==expected);
    hasRoot|=LuyThuaModulo.primitiveRoot(m,n);
   }
   check(hasRoot==LuyThuaModulo.coCanNguyenThuy(n));
  }
  check(LuyThuaModulo.valid(2,6));check(!LuyThuaModulo.valid(3,8));
  byte[] data=new byte[3500];new Random(42).nextBytes(data);
  List<byte[]> parts=FramePackets.split(1,data);Collections.reverse(parts);
  FramePackets.Assembler assembler=new FramePackets.Assembler();byte[] result=null;
  for(byte[] part:parts){byte[] value=assembler.accept(part,part.length);if(value!=null)result=value;check(assembler.accept(part,part.length)==null);}
  check(Arrays.equals(data,result));check(assembler.accept(new byte[2],2)==null);
  FramePackets.Assembler missing=new FramePackets.Assembler();
  check(missing.accept(parts.get(0),parts.get(0).length)==null);
  byte[] stale=FramePackets.split(0,data).get(0);check(assembler.accept(stale,stale.length)==null);
  try(JobService service=new JobService()) {
   JobService.Job job=service.submit("alice","abc");check(service.find(job.id,"bob")==null);
   long end=System.nanoTime()+5_000_000_000L;
   while(!job.state.equals("DONE")&&System.nanoTime()<end)Thread.sleep(10);
   check(job.state.equals("DONE")&&job.result.equals("ABC"));
   for(int i=0;i<12;i++)service.submit("alice","x");
   try {service.submit("alice","overflow");throw new AssertionError();}catch(java.util.concurrent.RejectedExecutionException expected){}
  }
  System.out.println("PASS helpers: strict dates, arithmetic brute force, frame reorder/duplicate/missing, job ownership/completion/queue capacity");
 }
}
''',encoding='utf-8')
    out=BUILD/'helper-checks';out.mkdir(exist_ok=True)
    run(['javac','-encoding','UTF-8','--release','17','-d',out,*COMMON,source])
    print(run(['java','-cp',out,'HelperChecks']).strip(),flush=True)
def protocol_tests():
    with server('01_tcp/01_datetime',5000):
        with socket.create_connection(('localhost',5000),timeout=3) as s: assert len(read_utf(s))>10
    with server('01_tcp/04_nhieu_client',5000):
        a=socket.create_connection(('localhost',5000),timeout=3)
        try: assert tcp_request('abc')=='ABC' # A không gửi, B vẫn được phục vụ.
        finally: a.close()
        assert tcp_request('xin chào')=='XIN CHÀO'
    with server('01_tcp/03_trao_doi_nhieu_luot',5000):
        with socket.create_connection(('localhost',5000),timeout=3) as s:
            for value in ['a','b']: write_utf(s,value);assert read_utf(s)==value.upper()
            write_utf(s,'QUIT');assert s.recv(1)==b''
    for path,arg,expected in [('07_giai_de_cu/2021/tcp','25/11/2021','02/12/2021'),('07_giai_de_cu/2022/tcp','23/11/2027','Day la 1 ngay tuyet voi')]:
        with server(path,5000): assert tcp_request(arg)==expected
    with tempfile.TemporaryDirectory(dir=BUILD) as temp:
        for data in [b'',bytes(range(256))*40]:
            file=Path(temp)/'input.bin';file.write_bytes(data)
            with server('01_tcp/05_truyen_file',5000,file):
                target=Path(temp)/'output.bin'
                run(['java','-cp',outputs['01_tcp/05_truyen_file'],'Client',target])
                assert hashlib.sha256(target.read_bytes()).digest()==hashlib.sha256(data).digest()
    with server('01_tcp/06_timeout_ngat_ket_noi',5000,1500):
        assert 'TIMEOUT' in run(['java','-cp',outputs['01_tcp/06_timeout_ngat_ket_noi'],'Client'])
    for path in ['02_udp/02_request_response','02_udp/03_nhieu_client_va_trang_thai','02_udp/04_timeout_gui_lai','02_udp/05_danh_so_chia_ghep_goi']:
        args=['drop-first'] if '04_' in path else []
        with server(path,5555,*args,udp=True):
            output=run(['java','-cp',outputs[path],'Client'])
            if '02_' in path: assert 'XIN CHÀO' in output
            if '03_' in path: assert all(x in output for x in ['DENY','OK','BYE'])
            if '04_' in path: assert 'XIN CHAO' in output and 'Thử lại' in output
            if '05_' in path: assert '3500' in output
    with server('07_giai_de_cu/2023',5000):
        assert 'hop le' in run(['java','-cp',outputs['07_giai_de_cu/2023'],'Client','14'])
        assert 'NO_SOLUTION' in run(['java','-cp',outputs['07_giai_de_cu/2023'],'Client','8'])
    with server('07_giai_de_cu/2025/doan_chuoi',5000):
        assert 'Chuc mung' in run(['java','-cp',outputs['07_giai_de_cu/2025/doan_chuoi'],'Client'])
    with server('05_he_thong_MVC/04_kiem_tra_tien_do_lay_ket_qua',8080):
        assert 'DONE' in run(['java','-cp',outputs['05_he_thong_MVC/04_kiem_tra_tien_do_lay_ket_qua'],'Client'])
    print('PASS protocols: TCP concurrency/session/date/file/timeout, UDP reply/session/retry/reassembly, exam 2023/2025, HTTP 202+poll',flush=True)
def links():
    import re
    broken=[]
    for path in R.rglob('*.md'):
        if 'build' in path.parts: continue
        for target in re.findall(r'\]\(([^)]+)\)',path.read_text(encoding='utf-8')):
            if '://' in target or target.startswith('#'): continue
            target=target.split('#')[0]
            if target and not (path.parent/target).exists(): broken.append((str(path.relative_to(R)),target))
    assert not broken,broken
    print('PASS Markdown local links',flush=True)
if __name__=='__main__':
    compile_all();helper_tests();protocol_tests();links();print('ALL CHECKS PASSED',flush=True)
