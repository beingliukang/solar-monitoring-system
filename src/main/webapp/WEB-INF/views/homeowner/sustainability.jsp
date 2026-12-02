<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Cost, Savings &amp; Sustainability" scope="request"/>
<c:set var="activeNav" value="sustainability" scope="request"/>

<jsp:include page="/WEB-INF/views/common/header.jsp"/>

<div class="app-container">
    <jsp:include page="/WEB-INF/views/common/sidebar.jsp"/>

    <main class="main-wrapper">
        <jsp:include page="/WEB-INF/views/common/topbar.jsp"/>
        <jsp:include page="/WEB-INF/views/common/toast.jsp"/>

        <div class="content-body fade-in">
            <!-- Header Toolbar & Date Range Filter -->
            <div class="card" style="margin-bottom: 2rem; padding: 1.25rem 1.75rem;">
                <form action="${pageContext.request.contextPath}/homeowner/sustainability" method="get" id="sustainabilityFilterForm" style="display:flex; align-items:center; justify-content:space-between; flex-wrap:wrap; gap:1.25rem;">
                    <div>
                        <h2 style="font-size: 1.35rem; margin: 0 0 0.25rem 0;">Cost, Savings &amp; Environmental Impact</h2>
                        <p style="font-size: 0.85rem; color: var(--text-muted); margin: 0;">Comprehensive financial and carbon offset telemetry audit.</p>
                    </div>

                    <div style="display:flex; align-items:center; gap:0.6rem; flex-wrap:wrap;">
                        <!-- Filter Pills -->
                        <div style="display:flex; align-items:center; gap:0.4rem; background: var(--bg-app); padding: 0.25rem; border-radius: var(--radius-sm); border: 1px solid var(--border-subtle);">
                            <a href="${pageContext.request.contextPath}/homeowner/sustainability?range=7"
                               class="btn btn-sm ${activeRange == '7' ? 'btn-primary' : 'btn-secondary'}" style="border:none;">
                                Last 7 Days
                            </a>
                            <a href="${pageContext.request.contextPath}/homeowner/sustainability?range=30"
                               class="btn btn-sm ${activeRange == '30' ? 'btn-primary' : 'btn-secondary'}" style="border:none;">
                                Last 30 Days
                            </a>
                        </div>

                        <!-- Custom Date Range -->
                        <div style="display:flex; align-items:center; gap:0.4rem;">
                            <input type="hidden" name="range" value="custom">
                            <input type="date" name="from" value="<c:out value="${startDate}"/>" style="padding:0.35rem 0.6rem; font-size:0.85rem;" required>
                            <span style="color:var(--text-muted);">&rarr;</span>
                            <input type="date" name="to" value="<c:out value="${endDate}"/>" style="padding:0.35rem 0.6rem; font-size:0.85rem;" required>
                            <button type="submit" class="btn btn-secondary btn-sm">Filter</button>
                        </div>
                    </div>
                </form>
            </div>

            <!-- Financial & Sustainability KPI Cards -->
            <div class="grid-4" style="margin-bottom: 2rem;">
                <!-- Solar Savings -->
                <div class="card kpi-card">
                    <div class="kpi-top">
                        <span class="kpi-label">Solar Financial Savings</span>
                        <div class="kpi-icon" style="background: var(--solar-emerald-light); color: var(--solar-emerald);">
                            <svg viewBox="0 0 24 24"><line x1="12" y1="1" x2="12" y2="23"></line><path d="M17 5H9.5a3.5 3.5 0 0 0 0 7h5a3.5 3.5 0 0 1 0 7H6"></path></svg>
                        </div>
                    </div>
                    <div class="kpi-value-row">
                        <span class="kpi-unit" style="font-size: 1.4rem; font-weight:700; color:var(--solar-emerald);">$</span>
                        <span class="kpi-number" style="color:var(--solar-emerald);"><c:out value="${totals.totalSavings}"/></span>
                    </div>
                    <div><span class="kpi-trend trend-up">Avoided Utility Cost</span></div>
                </div>

                <!-- Solar Generation Total -->
                <div class="card kpi-card">
                    <div class="kpi-top">
                        <span class="kpi-label">Clean Solar Generated</span>
                        <div class="kpi-icon" style="background: var(--solar-amber-light); color: var(--solar-amber);">
                            <svg viewBox="0 0 24 24"><circle cx="12" cy="12" r="5"></circle><line x1="12" y1="1" x2="12" y2="3"></line><line x1="12" y1="21" x2="12" y2="23"></line></svg>
                        </div>
                    </div>
                    <div class="kpi-value-row">
                        <span class="kpi-number"><c:out value="${totals.totalSolarKwh}"/></span>
                        <span class="kpi-unit">kWh</span>
                    </div>
                    <div><span class="kpi-trend trend-up">Self-Generation Total</span></div>
                </div>

                <!-- Self Consumption Percentage -->
                <div class="card kpi-card">
                    <div class="kpi-top">
                        <span class="kpi-label">Self-Consumption Ratio</span>
                        <div class="kpi-icon" style="background: var(--solar-sky-light); color: var(--solar-sky);">
                            <svg viewBox="0 0 24 24"><path d="M21.21 15.89A10 10 0 1 1 8 2.83"></path><path d="M22 12A10 10 0 0 0 12 2v10z"></path></svg>
                        </div>
                    </div>
                    <div class="kpi-value-row">
                        <span class="kpi-number"><c:out value="${totals.avgSelfConsumption}"/></span>
                        <span class="kpi-unit">%</span>
                    </div>
                    <div><span class="kpi-trend trend-neutral">Energy Used Locally</span></div>
                </div>

                <!-- CO2 Emissions Avoided -->
                <div class="card kpi-card">
                    <div class="kpi-top">
                        <span class="kpi-label">Estimated CO2 Avoided</span>
                        <div class="kpi-icon" style="background: rgba(16, 185, 129, 0.15); color: #059669;">
                            <svg viewBox="0 0 24 24"><path d="M12 2.69l5.66 5.66a8 8 0 1 1-11.31 0z"></path></svg>
                        </div>
                    </div>
                    <div class="kpi-value-row">
                        <span class="kpi-number" style="color:#059669;"><c:out value="${totals.totalCo2Kg}"/></span>
                        <span class="kpi-unit">kg CO2</span>
                    </div>
                    <div><span class="kpi-trend trend-up">0.385 kg/kWh Standard</span></div>
                </div>
            </div>

            <!-- Environmental Equivalency Banners -->
            <div style="display: grid; grid-template-columns: repeat(auto-fit, minmax(300px, 1fr)); gap: 1.25rem; margin-bottom: 2rem;">
                <div class="card" style="display: flex; align-items: center; gap: 1.25rem; padding: 1.25rem 1.5rem; background: linear-gradient(135deg, var(--bg-surface) 0%, rgba(16, 185, 129, 0.08) 100%);">
                    <div style="width: 48px; height: 48px; border-radius: 50%; background: rgba(16, 185, 129, 0.2); display: flex; align-items: center; justify-content: center; font-size: 1.5rem;">
                        &#x1F333;
                    </div>
                    <div>
                        <div style="font-size: 0.8rem; text-transform: uppercase; letter-spacing: 0.05em; color: var(--text-muted); font-weight: 700;">Carbon Absorption Equivalent</div>
                        <div style="font-size: 1.35rem; font-weight: 700; color: var(--text-primary);"><c:out value="${totals.equivalentTrees}"/> Urban Trees</div>
                        <div style="font-size: 0.78rem; color: var(--text-muted);">Annual CO2 sequestration offset benchmark</div>
                    </div>
                </div>

                <div class="card" style="display: flex; align-items: center; gap: 1.25rem; padding: 1.25rem 1.5rem; background: linear-gradient(135deg, var(--bg-surface) 0%, rgba(14, 165, 233, 0.08) 100%);">
                    <div style="width: 48px; height: 48px; border-radius: 50%; background: rgba(14, 165, 233, 0.2); display: flex; align-items: center; justify-content: center; font-size: 1.5rem;">
                        &#x1F697;
                    </div>
                    <div>
                        <div style="font-size: 0.8rem; text-transform: uppercase; letter-spacing: 0.05em; color: var(--text-muted); font-weight: 700;">Vehicle Emissions Avoided</div>
                        <div style="font-size: 1.35rem; font-weight: 700; color: var(--text-primary);"><c:out value="${totals.equivalentKmDriven}"/> km</div>
                        <div style="font-size: 0.78rem; color: var(--text-muted);">Standard internal combustion passenger vehicle equivalent</div>
                    </div>
                </div>
            </div>

            <!-- Interactive Visualizations -->
            <div class="grid-2-1" style="margin-bottom: 2rem;">
                <!-- Chart 1: Generation vs Grid Consumption -->
                <div class="card">
                    <div class="card-header">
                        <div class="card-title">
                            <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="var(--solar-amber)" stroke-width="2"><line x1="18" y1="20" x2="18" y2="10"></line><line x1="12" y1="20" x2="12" y2="4"></line><line x1="6" y1="20" x2="6" y2="14"></line></svg>
                            Solar Generation vs. Grid Import (kWh)
                        </div>
                    </div>
                    <div style="height: 300px; width: 100%;">
                        <canvas id="sustainabilityEnergyChart"></canvas>
                    </div>
                </div>

                <!-- Chart 2: Daily Financial Savings -->
                <div class="card">
                    <div class="card-header">
                        <div class="card-title">
                            <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="var(--solar-emerald)" stroke-width="2"><polyline points="23 6 13.5 15.5 8.5 10.5 1 18"></polyline><polyline points="17 6 23 6 23 12"></polyline></svg>
                            Daily Savings ($)
                        </div>
                    </div>
                    <div style="height: 300px; width: 100%;">
                        <canvas id="sustainabilitySavingsChart"></canvas>
                    </div>
                </div>
            </div>

            <!-- Daily Telemetry Audit Table -->
            <div class="card table-card">
                <div class="table-toolbar">
                    <div>
                        <h3 style="font-size: 1.15rem; margin: 0 0 0.2rem 0;">Daily Rollup Audit Log</h3>
                        <p style="font-size: 0.82rem; color: var(--text-muted); margin: 0;">Verified daily aggregates for the selected analysis period.</p>
                    </div>
                </div>

                <div class="table-responsive">
                    <table class="custom-table">
                        <thead>
                            <tr>
                                <th>Date</th>
                                <th>Solar Harvest (kWh)</th>
                                <th>Grid Drawn (kWh)</th>
                                <th>Battery Flow</th>
                                <th>Self-Consumption</th>
                                <th>Est. Cost ($)</th>
                                <th>Est. Savings ($)</th>
                                <th>CO2 Offset (kg)</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach var="row" items="${summaries}">
                                <tr>
                                    <td><strong><c:out value="${row.summaryDate}"/></strong></td>
                                    <td style="color:var(--solar-amber); font-weight:600;"><c:out value="${row.solarGeneratedKwh}"/></td>
                                    <td><c:out value="${row.gridConsumedKwh}"/></td>
                                    <td style="font-size:0.8rem; color:var(--text-muted);">
                                        +<c:out value="${row.batteryChargeKwh}"/> / -<c:out value="${row.batteryDischargeKwh}"/>
                                    </td>
                                    <td>
                                        <div style="display:flex; align-items:center; gap:0.5rem;">
                                            <span><c:out value="${row.selfConsumptionPct}"/>%</span>
                                            <div style="flex:1; max-width:60px; height:6px; background:var(--bg-app); border-radius:3px; overflow:hidden;">
                                                <div style="width: ${row.selfConsumptionPct}%; height:100%; background:var(--solar-emerald);"></div>
                                            </div>
                                        </div>
                                    </td>
                                    <td>$<c:out value="${row.estimatedCost}"/></td>
                                    <td style="color:var(--solar-emerald); font-weight:700;">+$<c:out value="${row.estimatedSavings}"/></td>
                                    <td style="color:#059669;"><c:out value="${row.co2AvoidedKg}"/></td>
                                </tr>
                            </c:forEach>
                        </tbody>
                    </table>
                </div>
            </div>

            <!-- Disclaimer Banner -->
            <div style="margin-top: 1.5rem; padding: 1rem 1.5rem; border-radius: var(--radius-md); background: var(--bg-surface); border: 1px dashed var(--border-subtle); display: flex; align-items: center; gap: 0.75rem; font-size: 0.85rem; color: var(--text-muted);">
                <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><circle cx="12" cy="12" r="10"></circle><line x1="12" y1="16" x2="12" y2="12"></line><line x1="12" y1="8" x2="12.01" y2="8"></line></svg>
                <span><strong>Transparency Notice:</strong> <c:out value="${totals.disclaimer}"/> Calculated using live time-of-use rates and EPA carbon equivalencies.</span>
            </div>
        </div>
    </main>
</div>

<!-- Embedded Chart Initialization Script -->
<script>
document.addEventListener("DOMContentLoaded", function() {
    const chartPayload = ${chartDataJson};
    if (!chartPayload || !chartPayload.labels) return;

    // Energy Generation vs Grid Consumption Chart
    const ctxEnergy = document.getElementById("sustainabilityEnergyChart");
    if (ctxEnergy) {
        new Chart(ctxEnergy, {
            type: "bar",
            data: {
                labels: chartPayload.labels,
                datasets: [
                    {
                        label: "Solar Generation (kWh)",
                        data: chartPayload.solarData,
                        backgroundColor: "rgba(245, 158, 11, 0.8)",
                        borderColor: "#f59e0b",
                        borderWidth: 1,
                        borderRadius: 4
                    },
                    {
                        label: "Grid Drawn (kWh)",
                        data: chartPayload.gridData,
                        backgroundColor: "rgba(14, 165, 233, 0.7)",
                        borderColor: "#0ea5e9",
                        borderWidth: 1,
                        borderRadius: 4
                    }
                ]
            },
            options: {
                responsive: true,
                maintainAspectRatio: false,
                plugins: {
                    legend: { position: "top" }
                },
                scales: {
                    y: { beginAtZero: true, grid: { color: "rgba(150, 150, 150, 0.1)" } },
                    x: { grid: { display: false } }
                }
            }
        });
    }

    // Financial Savings Chart
    const ctxSavings = document.getElementById("sustainabilitySavingsChart");
    if (ctxSavings) {
        new Chart(ctxSavings, {
            type: "line",
            data: {
                labels: chartPayload.labels,
                datasets: [
                    {
                        label: "Daily Savings ($)",
                        data: chartPayload.savingsData,
                        borderColor: "#10b981",
                        backgroundColor: "rgba(16, 185, 129, 0.15)",
                        borderWidth: 2.5,
                        fill: true,
                        tension: 0.35,
                        pointRadius: 3
                    }
                ]
            },
            options: {
                responsive: true,
                maintainAspectRatio: false,
                plugins: {
                    legend: { position: "top" }
                },
                scales: {
                    y: { beginAtZero: true, grid: { color: "rgba(150, 150, 150, 0.1)" } },
                    x: { grid: { display: false } }
                }
            }
        });
    }
});
</script>

<jsp:include page="/WEB-INF/views/common/footer.jsp"/>
