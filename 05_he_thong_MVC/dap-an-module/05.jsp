<%-- NGUON: Dap an tu bien soan; xem DE_KHUYET_MODULE.md bai 05. --%>
<%@ page contentType="text/html; charset=UTF-8" %>
<%
String state = (String) request.getAttribute("state");
if (state == null) { response.sendError(404); return; }
%>
<!doctype html>
<html><head>
<% if (!state.equals("DONE") && !state.equals("FAILED")) { %>
<meta http-equiv="refresh" content="1">
<% } %>
</head><body>
<p>Ma viec: ${id}</p>
<p>Trang thai: ${state}</p>
<p>Ket qua: ${result}</p>
</body></html>
