<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Smart Energy Planner" scope="request"/>
<c:set var="activeNav" value="recommendations" scope="request"/>

<jsp:include page="/WEB-INF/views/common/header.jsp"/>

<div class="app-container">
    <jsp:include page="/WEB-INF/views/common/sidebar.jsp"/>

    <main class="main-wrapper">
        <jsp:include page="/WEB-INF/views/common/topbar.jsp"/>
        <jsp:include page="/WEB-INF/views/common/toast.jsp"/>

        <div class="content-body fade-in">
            <!-- Planner Hero Banner & Live Tariff Overview -->
            <div style="background: var(--bg-surface); border: 1px solid var(--border-subtle); border-radius: var(--radius-lg); padding: 1.5rem 2rem; margin-bottom: 2rem; box-shadow: var(--shadow-sm); display: flex; justify-content: space-between; align-items: center; flex-wrap: wrap; gap: 1.5rem;">
                <div>
                    <div style="display: flex; align-items: center; gap: 0.6rem; margin-bottom: 0.4rem;">
                        <span class="badge ${activeTariff.category.badgeClass}" style="font-size: 0.85rem; padding: 0.35rem 0.8rem;">
                            <c:out value="${activeTariff.category.label}"/>: $<c:out value="${activeTariff.ratePerKwh}"/> / kWh
                        </span>
                        <span style="font-size: 0.85rem; color: var(--text-muted);"><c:out value="${activeTariff.name}"/> (<c:out value="${activeTariff.formattedRange}"/>)</span>
                    </div>
                    <h1 style="font-size: 1.65rem; margin: 0 0 0.4rem 0;">Smart Energy Planner</h1>
                    <p style="color: var(--text-secondary); margin: 0; font-size: 0.95rem; max-width: 650px;">
                        Explainable rule-based intelligence analyzing your solar production, household demand, battery state, and electricity tariff schedule to optimize self-consumption.
                    </p>
                </div>

                <div style="display: flex; gap: 1.25rem; flex-wrap: wrap;">
                    <div style="background: var(--bg-app); border: 1px solid var(--border-subtle); border-radius: var(--radius-md); padding: 0.9rem 1.25rem; text-align: center; min-width: 140px;">
                        <div style="font-size: 0.8rem; color: var(--text-muted); margin-bottom: 0.25rem;">Active Advice</div>
                        <div style="font-size: 1.6rem; font-weight: 700; color: var(--solar-amber);"><c:out value="${activeCount}"/></div>
                    </div>
                    <div style="background: var(--bg-app); border: 1px solid var(--border-subtle); border-radius: var(--radius-md); padding: 0.9rem 1.25rem; text-align: center; min-width: 140px;">
                        <div style="font-size: 0.8rem; color: var(--text-muted); margin-bottom: 0.25rem;">Est. Daily Savings</div>
                        <div style="font-size: 1.6rem; font-weight: 700; color: var(--solar-emerald);">+$<c:out value="${potentialSavings}"/></div>
                    </div>
                </div>
            </div>

            <!-- Filter Toolbar & View Selection -->
            <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 1.5rem; flex-wrap: wrap; gap: 1rem;">
                <div style="display: flex; gap: 0.5rem; flex-wrap: wrap;">
                    <a href="${pageContext.request.contextPath}/homeowner/recommendations?status=ALL"
                       class="btn btn-sm ${selectedStatus == 'ALL' ? 'btn-primary' : 'btn-secondary'}">All</a>
                    <a href="${pageContext.request.contextPath}/homeowner/recommendations?status=NEW"
                       class="btn btn-sm ${selectedStatus == 'NEW' ? 'btn-primary' : 'btn-secondary'}">New Actions</a>
                    <a href="${pageContext.request.contextPath}/homeowner/recommendations?status=VIEWED"
                       class="btn btn-sm ${selectedStatus == 'VIEWED' ? 'btn-primary' : 'btn-secondary'}">Reviewed</a>
                    <a href="${pageContext.request.contextPath}/homeowner/recommendations?status=DISMISSED"
                       class="btn btn-sm ${selectedStatus == 'DISMISSED' ? 'btn-primary' : 'btn-secondary'}">Dismissed History</a>
                </div>

                <div style="font-size: 0.85rem; color: var(--text-muted);">
                    Showing <c:out value="${recommendations.size()}"/> recommendations
                </div>
            </div>

            <div class="grid-2-1" style="align-items: start;">
                <!-- Main Recommendations List -->
                <div>
                    <c:choose>
                        <c:when test="${empty recommendations}">
                            <div class="card" style="text-align: center; padding: 4rem 2rem;">
                                <div style="font-size: 2.5rem; margin-bottom: 1rem; color: var(--text-muted);">&#x2728;</div>
                                <h3>No Recommendations Found</h3>
                                <p style="color: var(--text-muted); max-width: 450px; margin: 0.5rem auto 1.5rem auto;">
                                    Your solar and battery system is operating at peak efficiency with no current action items.
                                </p>
                                <a href="${pageContext.request.contextPath}/homeowner/dashboard" class="btn btn-secondary btn-sm">Return to Dashboard</a>
                            </div>
                        </c:when>
                        <c:otherwise>
                            <div style="display: flex; flex-direction: column; gap: 1.25rem;">
                                <c:forEach var="rec" items="${recommendations}">
                                    <div class="card" style="border-left: 4px solid ${rec.priority == 'HIGH' ? 'var(--solar-coral)' : (rec.priority == 'MEDIUM' ? 'var(--solar-amber)' : 'var(--solar-sky)')}; position: relative; transition: all var(--transition-smooth);">
                                        <div style="display: flex; justify-content: space-between; align-items: flex-start; flex-wrap: wrap; gap: 0.75rem; margin-bottom: 0.6rem;">
                                            <div style="display: flex; align-items: center; gap: 0.6rem; flex-wrap: wrap;">
                                                <span class="badge ${rec.priority.badgeClass}"><c:out value="${rec.priority.label}"/></span>
                                                <span class="badge" style="background: var(--bg-surface-subtle); color: var(--text-secondary);"><c:out value="${rec.category}"/></span>
                                                <span class="badge ${rec.status.badgeClass}"><c:out value="${rec.status.label}"/></span>
                                            </div>

                                            <c:if test="${rec.estimatedSavings > 0}">
                                                <div style="display: flex; align-items: center; gap: 0.35rem; color: var(--solar-emerald); font-weight: 700; font-size: 0.95rem;">
                                                    <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5"><polyline points="23 6 13.5 15.5 8.5 10.5 1 18"></polyline><polyline points="17 6 23 6 23 12"></polyline></svg>
                                                    Est. Impact: +$<c:out value="${rec.estimatedSavings}"/> / event
                                                </div>
                                            </c:if>
                                        </div>

                                        <h3 style="font-size: 1.15rem; margin: 0 0 0.5rem 0; line-height: 1.3;"><c:out value="${rec.title}"/></h3>
                                        
                                        <div style="background: var(--bg-app); border-radius: var(--radius-sm); padding: 0.85rem 1rem; border: 1px solid var(--border-subtle); margin-bottom: 1rem;">
                                            <div style="font-size: 0.75rem; text-transform: uppercase; letter-spacing: 0.05em; color: var(--text-muted); font-weight: 700; margin-bottom: 0.25rem;">
                                                Engine Reasoning
                                            </div>
                                            <p style="font-size: 0.9rem; color: var(--text-primary); margin: 0; line-height: 1.45;">
                                                <c:out value="${rec.reason}"/>
                                            </p>
                                        </div>

                                        <div style="display: flex; justify-content: space-between; align-items: center; flex-wrap: wrap; gap: 0.75rem; font-size: 0.8rem; color: var(--text-muted); padding-top: 0.5rem; border-top: 1px solid var(--border-subtle);">
                                            <div>
                                                <span>Generated: <c:out value="${rec.createdAt.toLocalDate()} ${rec.createdAt.toLocalTime().toString().substring(0,5)}"/></span>
                                                <c:if test="${not empty rec.deviceCode}">
                                                    <span style="margin-left: 0.75rem;">Hardware: <strong><c:out value="${rec.deviceCode}"/></strong> (<c:out value="${rec.deviceName}"/>)</span>
                                                </c:if>
                                            </div>

                                            <div style="display: flex; gap: 0.5rem;">
                                                <c:if test="${rec.status == 'NEW'}">
                                                    <form method="POST" action="${pageContext.request.contextPath}/homeowner/recommendations" style="display: inline;">
                                                        <input type="hidden" name="csrfToken" value="${csrfToken}"/>
                                                        <input type="hidden" name="action" value="view"/>
                                                        <input type="hidden" name="id" value="${rec.id}"/>
                                                        <button type="submit" class="btn btn-secondary btn-sm" style="padding: 0.25rem 0.65rem; font-size: 0.78rem;">Mark Reviewed</button>
                                                    </form>
                                                </c:if>
                                                <c:if test="${rec.status != 'DISMISSED'}">
                                                    <form method="POST" action="${pageContext.request.contextPath}/homeowner/recommendations" style="display: inline;">
                                                        <input type="hidden" name="csrfToken" value="${csrfToken}"/>
                                                        <input type="hidden" name="action" value="dismiss"/>
                                                        <input type="hidden" name="id" value="${rec.id}"/>
                                                        <button type="submit" class="btn btn-secondary btn-sm" style="padding: 0.25rem 0.65rem; font-size: 0.78rem;">Dismiss</button>
                                                    </form>
                                                </c:if>
                                            </div>
                                        </div>
                                    </div>
                                </c:forEach>
                            </div>
                        </c:otherwise>
                    </c:choose>
                </div>

                <!-- Right Sidebar: Time-of-Use Schedule & Optimization Tips -->
                <div style="display: flex; flex-direction: column; gap: 1.5rem;">
                    <!-- Active Tariff Periods Card -->
                    <div class="card">
                        <div class="card-header">
                            <div class="card-title">
                                <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="var(--solar-amber)" stroke-width="2"><circle cx="12" cy="12" r="10"></circle><polyline points="12 6 12 12 16 14"></polyline></svg>
                                Electricity Tariff Schedule
                            </div>
                        </div>

                        <p style="font-size: 0.85rem; color: var(--text-muted); margin-bottom: 1rem;">
                            Your smart planner continuously aligns energy recommendations with your active Time-of-Use rate periods.
                        </p>

                        <div style="display: flex; flex-direction: column; gap: 0.65rem;">
                            <c:forEach var="tp" items="${allActiveTariffs}">
                                <div style="display: flex; justify-content: space-between; align-items: center; padding: 0.65rem 0.85rem; border-radius: var(--radius-sm); border: 1px solid var(--border-subtle); background: ${tp.id == activeTariff.id ? 'var(--bg-surface-subtle)' : 'transparent'};">
                                    <div>
                                        <div style="font-size: 0.88rem; font-weight: 600;">
                                            <c:out value="${tp.name}"/>
                                            <c:if test="${tp.id == activeTariff.id}">
                                                <span class="badge badge-primary" style="font-size: 0.65rem; margin-left: 0.35rem;">NOW ACTIVE</span>
                                            </c:if>
                                        </div>
                                        <div style="font-size: 0.78rem; color: var(--text-muted);"><c:out value="${tp.formattedRange}"/></div>
                                    </div>
                                    <div style="text-align: right;">
                                        <div style="font-weight: 700; font-size: 0.95rem;">$<c:out value="${tp.ratePerKwh}"/></div>
                                        <div style="font-size: 0.72rem; color: var(--text-muted);">/ kWh</div>
                                    </div>
                                </div>
                            </c:forEach>
                        </div>
                    </div>

                    <!-- Rule Logic Transparency Card -->
                    <div class="card">
                        <div class="card-header">
                            <div class="card-title">
                                <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="var(--solar-sky)" stroke-width="2"><circle cx="12" cy="12" r="10"></circle><line x1="12" y1="16" x2="12" y2="12"></line><line x1="12" y1="8" x2="12.01" y2="8"></line></svg>
                                Explainable Engine Rules
                            </div>
                        </div>
                        <ul style="font-size: 0.85rem; color: var(--text-secondary); margin: 0; padding-left: 1.2rem; display: flex; flex-direction: column; gap: 0.5rem; line-height: 1.4;">
                            <li><strong>Solar Surge:</strong> Directs generation surplus to PowerVault storage when production exceeds house load by &gt;1.2 kW.</li>
                            <li><strong>Peak Shaving:</strong> Alerts 60 minutes before peak tariff window to curtail energy-intensive appliances.</li>
                            <li><strong>Storage Buffer:</strong> Protects battery health when reserve drops below critical 20% threshold.</li>
                            <li><strong>Hardware Health:</strong> Flags disconnected inverters and offline solar arrays for immediate dispatch.</li>
                        </ul>
                    </div>
                </div>
            </div>
        </div>
    </main>
</div>

<jsp:include page="/WEB-INF/views/common/footer.jsp"/>
