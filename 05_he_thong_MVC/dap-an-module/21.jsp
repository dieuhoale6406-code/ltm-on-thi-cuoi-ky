<%-- NGUON: Dap an tu bien soan; xem DE_KHUYET_MODULE.md bai 21. --%>
<%@ page contentType="text/html; charset=UTF-8" import="model.JobBean" %>
<%
JobBean job = (JobBean) request.getAttribute("job");
if (job == null) { response.sendError(403); return; }
String status = job.getStatus();
%>
<!doctype html>
<html><head>
<% if ("PENDING".equals(status) || "PROCESSING".equals(status)) { %>
<meta http-equiv="refresh" content="5">
<% } %>
</head><body>
<p>Ma viec: <%= job.getJobId() %></p>
<p>Trang thai: <%= status %></p>
</body></html>
