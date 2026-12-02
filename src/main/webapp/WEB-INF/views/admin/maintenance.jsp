<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Hardware Maintenance Center" scope="request"/>
<c:set var="activeNav" value="maintenance" scope="request"/>

<jsp:include page="/WEB-INF/views/common/header.jsp"/>

<div class="app-container">
    <jsp:include page="/WEB-INF/views/common/sidebar.jsp"/>

    <main class="main-wrapper">
        <jsp:include page="/WEB-INF/views/common/topbar.jsp"/>
        <jsp:include page="/WEB-INF/views/common/toast.jsp"/>

        <div class="content-body fade-in">
            <!-- Header Operations Banner -->
            <div style="background: var(--bg-surface); border: 1px solid var(--border-subtle); border-radius: var(--radius-lg); padding: 1.5rem 2rem; margin-bottom: 2rem; display: flex; justify-content: space-between; align-items: center; flex-wrap: wrap; gap: 1.5rem; box-shadow: var(--shadow-sm);">
                <div>
                    <h1 style="font-size: 1.6rem; margin: 0 0 0.35rem 0;">Hardware Maintenance Center</h1>
                    <p style="font-size: 0.9rem; color: var(--text-secondary); margin: 0; max-width: 650px;">
                        Algorithmic health scoring, real-time diagnostic auditing, and field technician dispatch ticketing for all physical solar and storage hardware.
                    </p>
                </div>

                <div style="display: flex; gap: 1rem; align-items: center; flex-wrap: wrap;">
                    <div style="background: var(--bg-app); border: 1px solid var(--border-subtle); border-radius: var(--radius-md); padding: 0.8rem 1.25rem; text-align: center;">
                        <div style="font-size: 0.75rem; text-transform: uppercase; color: var(--text-muted); font-weight: 700;">Open Tickets</div>
                        <div style="font-size: 1.6rem; font-weight: 700; color: ${openTicketsCount > 0 ? 'var(--solar-coral)' : 'var(--solar-emerald)'};">
                            <c:out value="${openTicketsCount}"/>
                        </div>
                    </div>

                    <button type="button" class="btn btn-primary" onclick="openCreateTicketModal()">
                        <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5"><line x1="12" y1="5" x2="12" y2="19"></line><line x1="5" y1="12" x2="19" y2="12"></line></svg>
                        Log Maintenance Ticket
                    </button>
                </div>
            </div>

            <!-- Section 1: Device Fleet Health Scores -->
            <div class="card table-card" style="margin-bottom: 2rem;">
                <div class="table-toolbar">
                    <div>
                        <h2 style="font-size: 1.25rem; margin: 0 0 0.25rem 0;">Fleet Health Score Matrix</h2>
                        <p style="font-size: 0.82rem; color: var(--text-muted); margin: 0;">Multi-factor algorithmic scores evaluating offline events, unresolved alerts, telemetry freshness, and yield.</p>
                    </div>
                </div>

                <div class="table-responsive">
                    <table class="custom-table">
                        <thead>
                            <tr>
                                <th>Code</th>
                                <th>Hardware Name &amp; Location</th>
                                <th>Type</th>
                                <th>Health Score</th>
                                <th>Condition</th>
                                <th>Active Alerts</th>
                                <th>Open Tickets</th>
                                <th>Hardware Status</th>
                                <th style="text-align: right;">Diagnostics</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach var="h" items="${healthScores}">
                                <tr>
                                    <td style="font-family: monospace; font-weight: 700;"><c:out value="${h.deviceCode}"/></td>
                                    <td>
                                        <strong><c:out value="${h.deviceName}"/></strong>
                                        <div style="font-size: 0.78rem; color: var(--text-muted);"><c:out value="${h.location}"/></div>
                                    </td>
                                    <td><c:out value="${h.deviceType}"/></td>
                                    <td style="min-width: 140px;">
                                        <div style="display: flex; align-items: center; gap: 0.6rem;">
                                            <span style="font-weight: 700; font-size: 0.95rem; width: 30px;"><c:out value="${h.healthScore}"/></span>
                                            <div style="flex: 1; height: 8px; background: var(--bg-app); border-radius: 4px; overflow: hidden; border: 1px solid var(--border-subtle);">
                                                <div style="width: ${h.healthScore}%; height: 100%; background: ${h.healthScore >= 90 ? 'var(--solar-emerald)' : (h.healthScore >= 70 ? 'var(--solar-sky)' : (h.healthScore >= 50 ? 'var(--solar-amber)' : 'var(--solar-coral)'))};"></div>
                                            </div>
                                        </div>
                                    </td>
                                    <td>
                                        <span class="badge ${h.gradeBadgeClass}"><c:out value="${h.grade}"/></span>
                                    </td>
                                    <td>
                                        <c:choose>
                                            <c:when test="${h.activeAlertsCount > 0}">
                                                <span class="badge badge-danger"><c:out value="${h.activeAlertsCount}"/> Active</span>
                                            </c:when>
                                            <c:otherwise>
                                                <span style="color: var(--text-muted); font-size: 0.85rem;">None</span>
                                            </c:otherwise>
                                        </c:choose>
                                    </td>
                                    <td>
                                        <c:choose>
                                            <c:when test="${h.openTicketsCount > 0}">
                                                <span class="badge badge-warning"><c:out value="${h.openTicketsCount}"/> Open</span>
                                            </c:when>
                                            <c:otherwise>
                                                <span style="color: var(--text-muted); font-size: 0.85rem;">0</span>
                                            </c:otherwise>
                                        </c:choose>
                                    </td>
                                    <td>
                                        <span class="badge ${h.status == 'ONLINE' ? 'badge-success' : (h.status == 'OFFLINE' ? 'badge-danger' : 'badge-warning')}">
                                            <c:out value="${h.status}"/>
                                        </span>
                                    </td>
                                    <td style="text-align: right;">
                                        <div style="display: flex; gap: 0.4rem; justify-content: flex-end;">
                                            <a href="${pageContext.request.contextPath}/admin/maintenance?action=detail&deviceId=${h.deviceId}" class="btn btn-secondary btn-sm">
                                                Inspect
                                            </a>
                                            <button type="button" class="btn btn-secondary btn-sm" onclick="openCreateTicketForDevice('${h.deviceId}', '${h.deviceCode}')">
                                                + Ticket
                                            </button>
                                        </div>
                                    </td>
                                </tr>
                            </c:forEach>
                        </tbody>
                    </table>
                </div>
            </div>

            <!-- Section 2: Maintenance Tickets Lifecycle Board -->
            <div class="card table-card">
                <div class="table-toolbar" style="flex-wrap: wrap; gap: 1rem;">
                    <div>
                        <h2 style="font-size: 1.25rem; margin: 0 0 0.25rem 0;">Field Service Tickets</h2>
                        <p style="font-size: 0.82rem; color: var(--text-muted); margin: 0;">Assigned maintenance dispatches, diagnosis descriptions, and resolution tracking.</p>
                    </div>

                    <!-- Ticket Filter Form -->
                    <form method="GET" action="${pageContext.request.contextPath}/admin/maintenance" style="display: flex; gap: 0.5rem; align-items: center; flex-wrap: wrap;">
                        <select name="status" onchange="this.form.submit()" style="padding: 0.35rem 0.6rem; font-size: 0.85rem;">
                            <option value="ALL" ${selectedStatus == 'ALL' ? 'selected' : ''}>All Statuses</option>
                            <option value="OPEN" ${selectedStatus == 'OPEN' ? 'selected' : ''}>Open</option>
                            <option value="IN_PROGRESS" ${selectedStatus == 'IN_PROGRESS' ? 'selected' : ''}>In Progress</option>
                            <option value="RESOLVED" ${selectedStatus == 'RESOLVED' ? 'selected' : ''}>Resolved</option>
                            <option value="CLOSED" ${selectedStatus == 'CLOSED' ? 'selected' : ''}>Closed</option>
                        </select>

                        <select name="severity" onchange="this.form.submit()" style="padding: 0.35rem 0.6rem; font-size: 0.85rem;">
                            <option value="ALL" ${selectedSeverity == 'ALL' ? 'selected' : ''}>All Severities</option>
                            <option value="CRITICAL" ${selectedSeverity == 'CRITICAL' ? 'selected' : ''}>Critical</option>
                            <option value="HIGH" ${selectedSeverity == 'HIGH' ? 'selected' : ''}>High</option>
                            <option value="MEDIUM" ${selectedSeverity == 'MEDIUM' ? 'selected' : ''}>Medium</option>
                            <option value="LOW" ${selectedSeverity == 'LOW' ? 'selected' : ''}>Low</option>
                        </select>
                    </form>
                </div>

                <div class="table-responsive">
                    <table class="custom-table">
                        <thead>
                            <tr>
                                <th>Ticket ID</th>
                                <th>Device</th>
                                <th>Issue Summary</th>
                                <th>Severity</th>
                                <th>Assigned Tech</th>
                                <th>Status</th>
                                <th>Logged Time</th>
                                <th style="text-align: right;">Lifecycle Action</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:choose>
                                <c:when test="${empty tickets}">
                                    <tr>
                                        <td colspan="8" style="text-align: center; padding: 2.5rem; color: var(--text-muted);">
                                            No maintenance tickets match the selected filter criteria.
                                        </td>
                                    </tr>
                                </c:when>
                                <c:otherwise>
                                    <c:forEach var="t" items="${tickets}">
                                        <tr>
                                            <td style="font-family: monospace; font-weight: 700; font-size: 0.88rem;">
                                                <c:out value="${t.ticketCode}"/>
                                            </td>
                                            <td>
                                                <a href="${pageContext.request.contextPath}/admin/maintenance?action=detail&deviceId=${t.deviceId}" style="text-decoration: underline; color: var(--text-primary);">
                                                    <strong><c:out value="${t.deviceCode}"/></strong>
                                                </a>
                                            </td>
                                            <td>
                                                <div style="font-weight: 600; font-size: 0.9rem;"><c:out value="${t.title}"/></div>
                                                <div style="font-size: 0.8rem; color: var(--text-muted); max-width: 320px; text-overflow: ellipsis; overflow: hidden; white-space: nowrap;">
                                                    <c:out value="${t.description}"/>
                                                </div>
                                            </td>
                                            <td>
                                                <span class="badge ${t.severity.badgeClass}"><c:out value="${t.severity.label}"/></span>
                                            </td>
                                            <td style="font-size: 0.88rem;">
                                                <c:out value="${t.assignedTo}"/>
                                            </td>
                                            <td>
                                                <span class="badge ${t.status.badgeClass}"><c:out value="${t.status.label}"/></span>
                                            </td>
                                            <td style="font-size: 0.8rem; color: var(--text-muted);">
                                                <c:out value="${t.createdAt.toLocalDate()}"/>
                                            </td>
                                            <td style="text-align: right;">
                                                <!-- Quick Status Update Form -->
                                                <form method="POST" action="${pageContext.request.contextPath}/admin/maintenance" style="display: inline-flex; align-items: center; gap: 0.35rem;">
                                                    <input type="hidden" name="csrfToken" value="${csrfToken}"/>
                                                    <input type="hidden" name="action" value="updateStatus"/>
                                                    <input type="hidden" name="ticketId" value="${t.id}"/>
                                                    <select name="status" onchange="this.form.submit()" style="padding: 0.25rem 0.5rem; font-size: 0.78rem;">
                                                        <option value="OPEN" ${t.status == 'OPEN' ? 'selected' : ''}>Open</option>
                                                        <option value="IN_PROGRESS" ${t.status == 'IN_PROGRESS' ? 'selected' : ''}>In Progress</option>
                                                        <option value="RESOLVED" ${t.status == 'RESOLVED' ? 'selected' : ''}>Resolved</option>
                                                        <option value="CLOSED" ${t.status == 'CLOSED' ? 'selected' : ''}>Closed</option>
                                                    </select>
                                                </form>
                                            </td>
                                        </tr>
                                    </c:forEach>
                                </c:otherwise>
                            </c:choose>
                        </tbody>
                    </table>
                </div>
            </div>
        </div>
    </main>
</div>

<!-- Modal: Log Maintenance Ticket -->
<div class="modal-backdrop" id="ticketModal" style="display: none; position: fixed; inset: 0; background: rgba(0,0,0,0.6); align-items: center; justify-content: center; z-index: 1000; padding: 1.5rem;">
    <div style="background: var(--bg-surface); border: 1px solid var(--border-subtle); border-radius: var(--radius-lg); max-width: 560px; width: 100%; box-shadow: var(--shadow-lg); overflow: hidden;">
        <div style="padding: 1.25rem 1.75rem; border-bottom: 1px solid var(--border-subtle); display: flex; justify-content: space-between; align-items: center;">
            <h3 style="margin: 0; font-size: 1.25rem;">Log Hardware Maintenance Ticket</h3>
            <button type="button" class="icon-btn" onclick="closeTicketModal()">&times;</button>
        </div>

        <form method="POST" action="${pageContext.request.contextPath}/admin/maintenance" style="padding: 1.5rem 1.75rem;">
            <input type="hidden" name="csrfToken" value="${csrfToken}"/>
            <input type="hidden" name="action" value="createTicket"/>

            <div style="margin-bottom: 1.2rem;">
                <label style="display: block; font-size: 0.85rem; font-weight: 600; margin-bottom: 0.4rem;">Target Hardware Device</label>
                <select name="deviceId" id="modalDeviceId" required style="width: 100%; padding: 0.6rem 0.8rem; font-size: 0.9rem;">
                    <c:forEach var="dev" items="${devices}">
                        <option value="${dev.id}">
                            <c:out value="${dev.deviceCode}"/> &bull; <c:out value="${dev.name}"/> (<c:out value="${dev.location}"/>)
                        </option>
                    </c:forEach>
                </select>
            </div>

            <div style="margin-bottom: 1.2rem;">
                <label style="display: block; font-size: 0.85rem; font-weight: 600; margin-bottom: 0.4rem;">Issue Summary Title</label>
                <input type="text" name="title" placeholder="e.g. Inverter communication failure or thermal derating" required minlength="5" maxlength="150" style="width: 100%; padding: 0.6rem 0.8rem; font-size: 0.9rem;">
            </div>

            <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 1rem; margin-bottom: 1.2rem;">
                <div>
                    <label style="display: block; font-size: 0.85rem; font-weight: 600; margin-bottom: 0.4rem;">Severity Level</label>
                    <select name="severity" style="width: 100%; padding: 0.6rem 0.8rem; font-size: 0.9rem;">
                        <option value="LOW">Low</option>
                        <option value="MEDIUM" selected>Medium</option>
                        <option value="HIGH">High</option>
                        <option value="CRITICAL">Critical</option>
                    </select>
                </div>
                <div>
                    <label style="display: block; font-size: 0.85rem; font-weight: 600; margin-bottom: 0.4rem;">Assigned Field Technician</label>
                    <input type="text" name="assignedTo" placeholder="e.g. Marcus Vance (Field Tech)" required style="width: 100%; padding: 0.6rem 0.8rem; font-size: 0.9rem;">
                </div>
            </div>

            <div style="margin-bottom: 1.5rem;">
                <label style="display: block; font-size: 0.85rem; font-weight: 600; margin-bottom: 0.4rem;">Diagnostic Symptoms &amp; Task Description</label>
                <textarea name="description" rows="4" placeholder="Detail error codes, thermal measurements, or physical damage observed..." required minlength="10" style="width: 100%; padding: 0.6rem 0.8rem; font-size: 0.9rem; font-family: inherit;"></textarea>
            </div>

            <div style="display: flex; justify-content: flex-end; gap: 0.75rem; border-top: 1px solid var(--border-subtle); padding-top: 1.25rem;">
                <button type="button" class="btn btn-secondary" onclick="closeTicketModal()">Cancel</button>
                <button type="submit" class="btn btn-primary">Create Service Ticket</button>
            </div>
        </form>
    </div>
</div>

<script>
function openCreateTicketModal() {
    document.getElementById("ticketModal").style.display = "flex";
}

function openCreateTicketForDevice(deviceId, deviceCode) {
    const sel = document.getElementById("modalDeviceId");
    if (sel) sel.value = deviceId;
    document.getElementById("ticketModal").style.display = "flex";
}

function closeTicketModal() {
    document.getElementById("ticketModal").style.display = "none";
}
</script>

<jsp:include page="/WEB-INF/views/common/footer.jsp"/>
