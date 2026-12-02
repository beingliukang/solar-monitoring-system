<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Hardware Diagnostics &bull; ${device.deviceCode}" scope="request"/>
<c:set var="activeNav" value="maintenance" scope="request"/>

<jsp:include page="/WEB-INF/views/common/header.jsp"/>

<div class="app-container">
    <jsp:include page="/WEB-INF/views/common/sidebar.jsp"/>

    <main class="main-wrapper">
        <jsp:include page="/WEB-INF/views/common/topbar.jsp"/>
        <jsp:include page="/WEB-INF/views/common/toast.jsp"/>

        <div class="content-body fade-in">
            <!-- Breadcrumb Navigation -->
            <div style="display: flex; align-items: center; gap: 0.5rem; margin-bottom: 1.5rem; font-size: 0.85rem; color: var(--text-muted);">
                <a href="${pageContext.request.contextPath}/admin/maintenance" style="color: var(--text-muted); text-decoration: underline;">Maintenance Center</a>
                <span>&rsaquo;</span>
                <span style="color: var(--text-primary); font-weight: 600;"><c:out value="${device.deviceCode}"/> Diagnostics</span>
            </div>

            <!-- Hardware Identity & Health Score Banner -->
            <div style="background: var(--bg-surface); border: 1px solid var(--border-subtle); border-radius: var(--radius-lg); padding: 1.75rem 2rem; margin-bottom: 2rem; display: flex; justify-content: space-between; align-items: center; flex-wrap: wrap; gap: 1.5rem; box-shadow: var(--shadow-sm);">
                <div>
                    <div style="display: flex; align-items: center; gap: 0.6rem; margin-bottom: 0.4rem;">
                        <span class="badge ${device.status == 'ONLINE' ? 'badge-success' : (device.status == 'OFFLINE' ? 'badge-danger' : 'badge-warning')}">
                            <c:out value="${device.status}"/>
                        </span>
                        <span style="font-family: monospace; font-weight: 700; color: var(--text-muted);"><c:out value="${device.deviceCode}"/></span>
                    </div>
                    <h1 style="font-size: 1.6rem; margin: 0 0 0.25rem 0;"><c:out value="${device.name}"/></h1>
                    <p style="font-size: 0.88rem; color: var(--text-muted); margin: 0;"><c:out value="${device.location}"/> &bull; Rated Capacity: <c:out value="${device.capacityKw}"/> kW &bull; Installed: <c:out value="${device.installedOn}"/></p>
                </div>

                <div style="display: flex; align-items: center; gap: 1.5rem; background: var(--bg-app); border: 1px solid var(--border-subtle); border-radius: var(--radius-md); padding: 1rem 1.5rem;">
                    <div style="text-align: right;">
                        <div style="font-size: 0.75rem; text-transform: uppercase; color: var(--text-muted); font-weight: 700;">Health Score</div>
                        <div style="font-size: 2.2rem; font-weight: 700; color: ${healthScore.healthScore >= 90 ? 'var(--solar-emerald)' : (healthScore.healthScore >= 70 ? 'var(--solar-sky)' : (healthScore.healthScore >= 50 ? 'var(--solar-amber)' : 'var(--solar-coral)'))};">
                            <c:out value="${healthScore.healthScore}"/> <span style="font-size: 1rem; color: var(--text-muted);">/ 100</span>
                        </div>
                    </div>
                    <span class="badge ${healthScore.gradeBadgeClass}" style="font-size: 0.9rem; padding: 0.4rem 0.8rem;">
                        <c:out value="${healthScore.grade}"/>
                    </span>
                </div>
            </div>

            <!-- Grid: Telemetry Stream & Service History Timeline -->
            <div class="grid-2-1">
                <!-- Recent Telemetry History -->
                <div class="card table-card">
                    <div class="card-header">
                        <div class="card-title">
                            <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="var(--solar-amber)" stroke-width="2"><circle cx="12" cy="12" r="5"></circle><line x1="12" y1="1" x2="12" y2="3"></line></svg>
                            Recent Telemetry Stream
                        </div>
                    </div>

                    <div class="table-responsive">
                        <table class="custom-table">
                            <thead>
                                <tr>
                                    <th>Timestamp</th>
                                    <th>Production (kW)</th>
                                    <th>Load (kW)</th>
                                    <th>Battery (%)</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:choose>
                                    <c:when test="${empty recentReadings}">
                                        <tr>
                                            <td colspan="4" style="text-align: center; padding: 2rem; color: var(--text-muted);">
                                                No recent telemetry broadcast recorded for this unit.
                                            </td>
                                        </tr>
                                    </c:when>
                                    <c:otherwise>
                                        <c:forEach var="r" items="${recentReadings}">
                                            <tr>
                                                <td style="font-family: monospace; font-size: 0.82rem;"><c:out value="${r.readingTime}"/></td>
                                                <td style="color: var(--solar-amber); font-weight: 600;"><c:out value="${r.productionKw}"/> kW</td>
                                                <td><c:out value="${r.consumptionKw}"/> kW</td>
                                                <td><c:out value="${r.batteryPercent}"/>%</td>
                                            </tr>
                                        </c:forEach>
                                    </c:otherwise>
                                </c:choose>
                            </tbody>
                        </table>
                    </div>
                </div>

                <!-- Maintenance Service Timeline -->
                <div class="card">
                    <div class="card-header" style="justify-content: space-between;">
                        <div class="card-title">
                            <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="var(--solar-sky)" stroke-width="2"><path d="M14.7 6.3a1 1 0 0 0 0 1.4l1.6 1.6a1 1 0 0 0 1.4 0l3.77-3.77a6 6 0 0 1-7.94 7.94l-6.91 6.91a2.12 2.12 0 0 1-3-3l6.91-6.91a6 6 0 0 1 7.94-7.94l-3.76 3.76z"></path></svg>
                            Service History
                        </div>
                        <a href="${pageContext.request.contextPath}/admin/maintenance" class="btn btn-secondary btn-sm">+ Log Ticket</a>
                    </div>

                    <c:choose>
                        <c:when test="${empty deviceTickets}">
                            <div style="text-align: center; padding: 2.5rem 1rem; color: var(--text-muted);">
                                <p style="margin: 0; font-size: 0.88rem;">No maintenance tickets on record for this hardware.</p>
                            </div>
                        </c:when>
                        <c:otherwise>
                            <div style="display: flex; flex-direction: column; gap: 1rem; padding-top: 0.5rem;">
                                <c:forEach var="t" items="${deviceTickets}">
                                    <div style="padding: 0.85rem; border: 1px solid var(--border-subtle); border-radius: var(--radius-sm); background: var(--bg-app);">
                                        <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 0.35rem;">
                                            <span style="font-family: monospace; font-weight: 700; font-size: 0.82rem;"><c:out value="${t.ticketCode}"/></span>
                                            <span class="badge ${t.status.badgeClass}"><c:out value="${t.status.label}"/></span>
                                        </div>
                                        <div style="font-weight: 600; font-size: 0.9rem; margin-bottom: 0.25rem;"><c:out value="${t.title}"/></div>
                                        <p style="font-size: 0.8rem; color: var(--text-muted); margin: 0 0 0.5rem 0; line-height: 1.35;"><c:out value="${t.description}"/></p>
                                        <div style="display: flex; justify-content: space-between; font-size: 0.75rem; color: var(--text-muted);">
                                            <span>Tech: <c:out value="${t.assignedTo}"/></span>
                                            <span><c:out value="${t.createdAt.toLocalDate()}"/></span>
                                        </div>
                                    </div>
                                </c:forEach>
                            </div>
                        </c:otherwise>
                    </c:choose>
                </div>
            </div>
        </div>
    </main>
</div>

<jsp:include page="/WEB-INF/views/common/footer.jsp"/>
