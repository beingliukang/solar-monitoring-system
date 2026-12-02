<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Electricity Tariff Management" scope="request"/>
<c:set var="activeNav" value="tariffs" scope="request"/>

<jsp:include page="/WEB-INF/views/common/header.jsp"/>

<div class="app-container">
    <jsp:include page="/WEB-INF/views/common/sidebar.jsp"/>

    <main class="main-wrapper">
        <jsp:include page="/WEB-INF/views/common/topbar.jsp"/>
        <jsp:include page="/WEB-INF/views/common/toast.jsp"/>

        <div class="content-body fade-in">
            <!-- Active Rate Banner -->
            <div style="background: var(--bg-surface); border: 1px solid var(--border-subtle); border-radius: var(--radius-lg); padding: 1.25rem 1.75rem; margin-bottom: 2rem; display: flex; justify-content: space-between; align-items: center; flex-wrap: wrap; gap: 1rem;">
                <div>
                    <div style="font-size: 0.8rem; text-transform: uppercase; letter-spacing: 0.05em; color: var(--text-muted); font-weight: 700; margin-bottom: 0.25rem;">Live System Rate</div>
                    <div style="display: flex; align-items: center; gap: 0.75rem;">
                        <span class="badge ${activeTariff.category.badgeClass}" style="font-size: 0.95rem; padding: 0.35rem 0.85rem;">
                            <c:out value="${activeTariff.category.label}"/>
                        </span>
                        <h2 style="margin: 0; font-size: 1.5rem;">$<c:out value="${activeTariff.ratePerKwh}"/> <span style="font-size: 0.9rem; font-weight: normal; color: var(--text-muted);">/ kWh</span></h2>
                        <span style="color: var(--text-muted); font-size: 0.88rem;">(<c:out value="${activeTariff.name}"/> &bull; <c:out value="${activeTariff.formattedRange}"/>)</span>
                    </div>
                </div>

                <button type="button" class="btn btn-primary" onclick="openAddModal()">
                    <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5"><line x1="12" y1="5" x2="12" y2="19"></line><line x1="5" y1="12" x2="19" y2="12"></line></svg>
                    Create Tariff Period
                </button>
            </div>

            <!-- Tariff Periods Table Card -->
            <div class="card table-card">
                <div class="table-toolbar">
                    <div>
                        <h3 style="font-size: 1.2rem; margin: 0 0 0.2rem 0;">Configured Rate Schedules</h3>
                        <p style="font-size: 0.85rem; color: var(--text-muted); margin: 0;">Time-of-Use pricing utilized by the recommendation engine and financial calculators.</p>
                    </div>
                </div>

                <div class="table-responsive">
                    <table class="custom-table">
                        <thead>
                            <tr>
                                <th>Schedule Name</th>
                                <th>Category</th>
                                <th>Time Interval</th>
                                <th>Rate per kWh</th>
                                <th>Status</th>
                                <th style="text-align: right;">Actions</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach var="t" items="${tariffs}">
                                <tr style="${t.id == activeTariff.id ? 'background: var(--bg-surface-subtle);' : ''}">
                                    <td>
                                        <strong><c:out value="${t.name}"/></strong>
                                        <c:if test="${t.id == activeTariff.id}">
                                            <span class="badge badge-primary" style="font-size: 0.68rem; margin-left: 0.4rem;">ACTIVE NOW</span>
                                        </c:if>
                                    </td>
                                    <td>
                                        <span class="badge ${t.category.badgeClass}"><c:out value="${t.category.label}"/></span>
                                    </td>
                                    <td style="font-family: monospace; font-size: 0.9rem;">
                                        <c:out value="${t.formattedRange}"/>
                                    </td>
                                    <td style="font-weight: 700; font-size: 1rem;">
                                        $<c:out value="${t.ratePerKwh}"/>
                                    </td>
                                    <td>
                                        <span class="badge ${t.active ? 'badge-success' : 'badge-muted'}">
                                            <c:out value="${t.active ? 'Enabled' : 'Disabled'}"/>
                                        </span>
                                    </td>
                                    <td style="text-align: right;">
                                        <div style="display: flex; gap: 0.4rem; justify-content: flex-end;">
                                            <!-- Toggle Active Form -->
                                            <form method="POST" action="${pageContext.request.contextPath}/admin/tariffs" style="display:inline;">
                                                <input type="hidden" name="csrfToken" value="${csrfToken}"/>
                                                <input type="hidden" name="action" value="toggle"/>
                                                <input type="hidden" name="id" value="${t.id}"/>
                                                <input type="hidden" name="active" value="${!t.active}"/>
                                                <button type="submit" class="btn btn-secondary btn-sm" title="${t.active ? 'Deactivate' : 'Activate'}">
                                                    <c:out value="${t.active ? 'Disable' : 'Enable'}"/>
                                                </button>
                                            </form>

                                            <!-- Edit Button -->
                                            <button type="button" class="btn btn-secondary btn-sm"
                                                    onclick="openEditModal('${t.id}', '${t.name}', '${t.startTime}', '${t.endTime}', '${t.ratePerKwh}', '${t.category}', ${t.active})">
                                                Edit
                                            </button>

                                            <!-- Delete Form -->
                                            <form method="POST" action="${pageContext.request.contextPath}/admin/tariffs" style="display:inline;" onsubmit="return confirm('Delete this tariff period?');">
                                                <input type="hidden" name="csrfToken" value="${csrfToken}"/>
                                                <input type="hidden" name="action" value="delete"/>
                                                <input type="hidden" name="id" value="${t.id}"/>
                                                <button type="submit" class="btn btn-sm" style="background: rgba(239, 68, 68, 0.1); color: var(--solar-coral); border: 1px solid rgba(239, 68, 68, 0.2);">Delete</button>
                                            </form>
                                        </div>
                                    </td>
                                </tr>
                            </c:forEach>
                        </tbody>
                    </table>
                </div>
            </div>
        </div>
    </main>
</div>

<!-- Modal: Create / Edit Tariff Period -->
<div class="modal-backdrop" id="tariffModal" style="display: none; position: fixed; inset: 0; background: rgba(0,0,0,0.6); align-items: center; justify-content: center; z-index: 1000; padding: 1.5rem;">
    <div style="background: var(--bg-surface); border: 1px solid var(--border-subtle); border-radius: var(--radius-lg); max-width: 500px; width: 100%; box-shadow: var(--shadow-lg); overflow: hidden;">
        <div style="padding: 1.25rem 1.75rem; border-bottom: 1px solid var(--border-subtle); display: flex; justify-content: space-between; align-items: center;">
            <h3 id="modalTitle" style="margin: 0; font-size: 1.2rem;">Create Tariff Period</h3>
            <button type="button" class="icon-btn" onclick="closeModal()">&times;</button>
        </div>

        <form method="POST" action="${pageContext.request.contextPath}/admin/tariffs" id="tariffForm" style="padding: 1.5rem 1.75rem;">
            <input type="hidden" name="csrfToken" value="${csrfToken}"/>
            <input type="hidden" name="action" id="formAction" value="create"/>
            <input type="hidden" name="id" id="tariffId" value=""/>

            <div style="margin-bottom: 1.2rem;">
                <label style="display: block; font-size: 0.85rem; font-weight: 600; margin-bottom: 0.4rem;">Period Name</label>
                <input type="text" name="name" id="tariffName" placeholder="e.g. Afternoon Peak Window" required style="width: 100%; padding: 0.6rem 0.8rem; font-size: 0.9rem;">
            </div>

            <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 1rem; margin-bottom: 1.2rem;">
                <div>
                    <label style="display: block; font-size: 0.85rem; font-weight: 600; margin-bottom: 0.4rem;">Start Time (24h)</label>
                    <input type="time" name="startTime" id="tariffStartTime" required style="width: 100%; padding: 0.6rem 0.8rem; font-size: 0.9rem;">
                </div>
                <div>
                    <label style="display: block; font-size: 0.85rem; font-weight: 600; margin-bottom: 0.4rem;">End Time (24h)</label>
                    <input type="time" name="endTime" id="tariffEndTime" required style="width: 100%; padding: 0.6rem 0.8rem; font-size: 0.9rem;">
                </div>
            </div>

            <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 1rem; margin-bottom: 1.2rem;">
                <div>
                    <label style="display: block; font-size: 0.85rem; font-weight: 600; margin-bottom: 0.4rem;">Rate ($ / kWh)</label>
                    <input type="number" step="0.0001" min="0.0001" max="5.0000" name="ratePerKwh" id="tariffRate" placeholder="0.2500" required style="width: 100%; padding: 0.6rem 0.8rem; font-size: 0.9rem;">
                </div>
                <div>
                    <label style="display: block; font-size: 0.85rem; font-weight: 600; margin-bottom: 0.4rem;">Category</label>
                    <select name="category" id="tariffCategory" style="width: 100%; padding: 0.6rem 0.8rem; font-size: 0.9rem;">
                        <option value="OFF_PEAK">Off-Peak</option>
                        <option value="STANDARD" selected>Standard</option>
                        <option value="PEAK">Peak Demand</option>
                    </select>
                </div>
            </div>

            <div style="margin-bottom: 1.5rem; display: flex; align-items: center; gap: 0.5rem;">
                <input type="checkbox" name="active" id="tariffActive" value="true" checked style="width: 16px; height: 16px;">
                <label for="tariffActive" style="font-size: 0.88rem; cursor: pointer;">Enable this tariff period immediately</label>
            </div>

            <div style="display: flex; justify-content: flex-end; gap: 0.75rem; border-top: 1px solid var(--border-subtle); padding-top: 1.25rem;">
                <button type="button" class="btn btn-secondary" onclick="closeModal()">Cancel</button>
                <button type="submit" class="btn btn-primary" id="modalSubmitBtn">Save Tariff Period</button>
            </div>
        </form>
    </div>
</div>

<script>
function openAddModal() {
    document.getElementById("modalTitle").innerText = "Create Tariff Period";
    document.getElementById("formAction").value = "create";
    document.getElementById("tariffId").value = "";
    document.getElementById("tariffName").value = "";
    document.getElementById("tariffStartTime").value = "08:00";
    document.getElementById("tariffEndTime").value = "18:00";
    document.getElementById("tariffRate").value = "0.1800";
    document.getElementById("tariffCategory").value = "STANDARD";
    document.getElementById("tariffActive").checked = true;
    document.getElementById("tariffModal").style.display = "flex";
}

function openEditModal(id, name, start, end, rate, category, active) {
    document.getElementById("modalTitle").innerText = "Edit Tariff Period";
    document.getElementById("formAction").value = "update";
    document.getElementById("tariffId").value = id;
    document.getElementById("tariffName").value = name;
    document.getElementById("tariffStartTime").value = start.substring(0, 5);
    document.getElementById("tariffEndTime").value = end.substring(0, 5);
    document.getElementById("tariffRate").value = rate;
    document.getElementById("tariffCategory").value = category;
    document.getElementById("tariffActive").checked = active;
    document.getElementById("tariffModal").style.display = "flex";
}

function closeModal() {
    document.getElementById("tariffModal").style.display = "none";
}
</script>

<jsp:include page="/WEB-INF/views/common/footer.jsp"/>
