# React Frontend — LRM-ITEHS-REACT-v1

## 1. Agent mandate
Act as a senior full-stack developer responsible for the separate React SPA. Read Java25_Backend_README.md and inspect actual OpenAPI/DTOs before coding. The modern sections override the historical appendix, which preserves every legacy detail for traceability. Preserve business workflows, bilingual labels, visual hierarchy, field semantics and CRUD behavior, not Thymeleaf/jQuery implementation. Plan files and contracts first; implement one feature at a time. No invented endpoints or fields.

## 2. Stack and installation
React 19.3 (react and react-dom same patch; proposed 19.3.1), Vite 8.3 (proposed 8.3.8), JavaScript JSX, Axios, Tailwind CSS 4 and Bootstrap 5. Java 25 is backend only; Node.js runs frontend tooling. Use Node 24 LTS as proposed baseline, verify Vite and plugin engines. React Router for navigation, React hooks for local state, optional React Hook Form or TanStack Query only with approval. Use ESLint, Vitest, React Testing Library and browser E2E tests. Modern browsers; IE11 is not supported. No CDN, jQuery, Thymeleaf or direct DOM manipulation. Keep package-lock.json and exact versions. Check npm view vite@8.3.8 engines, npm view @vitejs/plugin-react peerDependencies, npm view @tailwindcss/vite peerDependencies, then select compatible released versions and npm ci. Do not silently upgrade requested minor versions.

```powershell
npm create vite@8.3.0 LRM-ITEHS-REACT-v1 -- --template react
```
The create-vite generator version is independent of Vite; if that generator version does not exist, use a verified compatible create-vite release and pin Vite itself. Use lowercase package name lrm-itehs-react-v1 if npm rejects uppercase directory name. Install react@19.3.1 react-dom@19.3.1 axios bootstrap react-router-dom tailwindcss @tailwindcss/vite and vite@8.3.8 as appropriate, after peer checks. Use npm install --save-exact for approved versions. Run npm run dev, npm run build, npm run preview and tests. References: https://react.dev/versions ; https://www.npmjs.com/package/vite?activeTab=versions ; https://vite.dev/guide/ ; https://tailwindcss.com/docs/installation/using-vite .

## 3. Structure and layout migration
```text
src/
  app/                 # router, providers
  layouts/CoreLayout.jsx
  components/          # Header, Sidebar, Modal, DataTable, Pagination, FormField, Toast
  features/itehs/
    appSetup/          # AppSetupPage, AppSetupForm, AppSetupTable, api, hooks
    moduleSetup/
    privilegeSetup/
    reportSetup/
    templateSetup/
    userSetup/
    subModuleSetup/
    subReportSetup/
    subOptionSetup/
    templateConfigSetup/
  api/http.js
  auth/
  hooks/
  styles/
  locales/
  main.jsx
```
corelayout → CoreLayout with header/sidebar/outlet; core_css → local styles; core_js → ES module imports; core_header → Header; core_sidebar/core_left_sidebar → Sidebar; core_modal/deleteModal → controlled accessible confirmation modal. Every legacy page and fragment in appendix maps to a feature page, tab, form or table component. appMain/appTable/create/edit fragments become feature components, not separate HTML documents. Loader and tab orchestration become route mounting, selected tab state and useEffect/custom hooks. Preserve lazy tab loading, dependent dropdowns and form reset behavior. No duplicate listeners. Use React keys from stable IDs.

Inspect local MEDAS screenshot and primary/secondary CSS paths in appendix before styling. They were not supplied. Use Tailwind for layout/spacing and Bootstrap for agreed component styling; avoid two competing reset systems. Prefer selective Bootstrap CSS imports or disable Tailwind preflight if using Bootstrap reset; document CSS order and test. Use React-controlled modal/tabs, not Bootstrap JS DOM mutation. Preserve Arabic/English and set document lang/dir based on locale, logical spacing, RTL layout, accessible labels and keyboard focus. Never render untrusted HTML with dangerouslySetInnerHTML. Template content is text unless approved sanitization policy exists.

## 4. Axios and gateway contract
Frontend always calls gateway, never Eureka or service instance. Proposed base URL http://localhost:8888/itehs, matching backend guide; confirm actual route and prefix. Vite env is public, never store secrets. For development use direct gateway with CORS allowing localhost:5173, or Vite proxy with relative base /itehs (proxy target gateway, no rewrite); choose one. Production HTTPS and same-origin reverse proxy preferred.
```js
// src/api/http.js
import axios from 'axios';
export const http = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || 'http://localhost:8888/itehs',
  timeout: 15000,
  headers: { Accept: 'application/json' }
});
```
Auth provider supplies access token in memory for bearer mode; attach Authorization via interceptor and eject on cleanup. Cookie mode uses withCredentials and agreed CSRF header instead. Never store passwords or long-lived tokens in localStorage; do not log headers. Handle 401 with controlled reauthentication, 403 with access denied, 404 with missing record, 409 with conflict, 400 with field errors, 5xx/network with retry option for reads. No infinite refresh loops or automatic mutation retry. Backend enforces RBAC even when UI hides buttons.

## 5. Canonical AppSetup API and rendering
```js
import { http } from '../../../api/http';
const root = '/itehs_app_setup_rest';
export const appApi = {
  page: (params, signal) => http.get(`${root}/page`, { params, signal }).then(r => r.data),
  details: id => http.get(`${root}/details/${encodeURIComponent(id)}`).then(r => r.data),
  create: dto => http.post(`${root}/create`, dto).then(r => r.data),
  update: (id, dto) => http.put(`${root}/update/${encodeURIComponent(id)}`, dto).then(r => r.data),
  remove: id => http.delete(`${root}/delete_soft/${encodeURIComponent(id)}`)
};
```
Use actual module endpoint inventory in appendix; do not assume uniform routes. Legacy deletedBy query parameter is removed in proposed modern API because server derives principal; confirm backend contract. Hard delete separate and permission-gated. JSON DTO uses exact camelCase fields. AppSetup fields include appName, appTitleEn, appTitleAr, appDescription, status, colorCode, appCode, emojiCode, displayStatus, orderNo. Do not submit audit fields. Keep ID strings if values may exceed JS safe integer; agree JSON serialization with backend. Validate numeric fields before converting; blank is not zero.

### State-driven server pagination and search
```jsx
import { useEffect, useState } from 'react';
import { appApi } from './api';
export function useAppPage() {
  const [query, setQuery] = useState({ keyword: '', status: '', page: 0, size: 10 });
  const [result, setResult] = useState(null);
  const [error, setError] = useState(null);
  const [loading, setLoading] = useState(true);
  const [revision, setRevision] = useState(0);
  useEffect(() => {
    const controller = new AbortController();
    let active = true;
    setLoading(true); setError(null);
    const timer = setTimeout(async () => {
      try {
        const data = await appApi.page(query, controller.signal);
        if (!active) return;
        if (query.page > 0 && query.page >= data.totalPages) {
          setQuery(q => ({ ...q, page: Math.max(0, data.totalPages - 1) }));
        } else setResult(data);
      } catch (e) { if (active && !controller.signal.aborted) setError(e); }
      finally { if (active) setLoading(false); }
    }, 250);
    return () => { active = false; clearTimeout(timer); controller.abort(); };
  }, [query, revision]);
  return { query, result, error, loading,
    filter: patch => setQuery(q => ({ ...q, ...patch, page: 0 })),
    goTo: page => setQuery(q => ({ ...q, page })),
    reload: () => setRevision(n => n + 1) };
}
```
Illustrative hook: render loading/error/empty states distinctly; do not show stale data as current. Table uses result.content.map(row => JSX), escaped text by default. Row number = result.number * result.size + index + 1. Page info uses totalElements; previous disabled at zero, next disabled at last page; hide pager when <=1 page. Filter changes reset page zero; preserve filters on mutation. Never filter only current page. Axios params handles encoding. Use correct column count for empty row (legacy AppSetup nine). No DataTables plugin on React-owned table. Abort stale requests and test StrictMode effect cleanup.

### Form submission and CRUD lifecycle
Use controlled form inputs and explicit create/edit mode, not hidden DOM IDs. onSubmit prevents default, validates, constructs allowlisted DTO, disables submit while pending, awaits POST or PUT, clears form and reloads only on success. On failure retain inputs and map server field errors. Edit fetches details, handles missing record and races, populates form including status/orderNo/displayStatus. Cancel resets without network mutation. Delete opens accessible confirmation, awaits soft delete, refreshes current page; last-page correction handled by hook. Never optimistically remove rows before server confirms. Example handler inside component:
```jsx
async function save(event) {
  event.preventDefault();
  if (saving) return;
  const dto = validateAndBuildDto(form); // implement using actual DTO constraints
  if (!dto) return;
  setSaving(true); setError(null);
  try {
    if (editingId == null) await appApi.create(dto);
    else await appApi.update(editingId, dto);
    resetForm(); reload();
  } catch (e) { setError(e); }
  finally { setSaving(false); }
}
```
This is a component fragment, not standalone code. Implement validation and error normalization. For parent dropdowns load active/all according to actual endpoint, retain existing inactive parent on edit if policy allows, clear dependent selections on change, cancel stale option loads. SubOption parent type controls mutually exclusive module/submodule IDs. Association forms preserve both IDs; user forms never display existing password or hash. Do not assume all modules support hard delete.

## 6. Module migration and testing
For every script in appendix map initializer → hook/page, save/validate → form, create/update/details/delete → API module, build table/pager → reusable React components, filter → query state, safeText → JSX escaping, error handler → normalized error UI. Preserve all original field and endpoint inventories, including user, module, privilege, report, subreport, submodule, suboption, template and template config. Inspect association workflows and user monitor from backend before adding UI; no invented routes. Keep feature state independent across tabs. Test all CRUD, required fields, 400/401/403/404/409/500, duplicate submissions, cancellation, stale requests, parent selection, page boundaries, Arabic/English, RTL, keyboard, responsive layout, gateway unavailable and real gateway integration. Verify npm ci/build/lint/test and actual browser; report blockers and changes. No claim of runtime compatibility until tested.

## 7. Delivery phases
First build reusable shell and mock API contract if backend unavailable (clearly mark mocks); then connect AppSetup through gateway after backend direct REST tests pass. Expand to child and association screens, RBAC and remaining tabs. Deploy static dist separately, with SPA history fallback and HTTPS. Future optional query caching, telemetry, CI/CD and container deployment only after approval. No direct database access from React.

## Appendix — complete legacy frontend guide (historical evidence only)
All original content follows verbatim to retain every fragment, DOM ID, endpoint and script detail. Do not execute legacy Thymeleaf, jQuery, IE11 or Bootstrap 3 instructions in the new SPA. Modern rules above override them. Use source excerpts as behavioral specifications, not code to paste.

# KNG Frontend Development Guide — Thymeleaf, AJAX and IE11

## 1. Instructions for agentic coding tools
Use KNG-ITEHS as the reference implementation. Preserve Java 8 / Spring Boot 2.7.6 backend contracts, Thymeleaf layout dialect, Bootstrap 3.3.7, Font Awesome 4.7.0, jQuery and IE11 compatibility. Use local assets, no CDN, React, Bootstrap 5, fetch, arrow functions, let/const, template literals, optional chaining or Promise-dependent code without explicit approval. Use ES5 var, ordinary functions and $.ajax callbacks. Keep Arabic/English labels and RTL layout. Read the companion Java8_Backend_README.md before implementing endpoints.

Local reference paths for the agent:
- `D:\LRM AI\template to refer\KNG-ITEHS`
- `D:\LRM AI\template to refer\Look and feel of medas\Look and feel of medas.png`
- `D:\LRM AI\template to refer\Primary and Secondary text_look and feel\`

The separate MEDAS screenshot and CSS directory were not uploaded. Inspect them locally before deciding colors, fonts, primary/secondary text classes or visual fidelity. Do not invent their contents. The existing archive supplies the baseline CSS and layout only.

## 2. Architecture and rendering lifecycle
Thymeleaf renders the page shell and fragments on the server. AJAX retrieves JSON after the page loads; JavaScript transforms DTO fields into table rows, select options, form values or status labels. Do not confuse Thymeleaf fragment replacement (server-side) with AJAX JSON rendering (browser-side). Keep MVC page routes separate from REST JSON routes. Resolve the WAR context using the existing IE11_contextPath variable; do not hardcode /itehs or localhost. Check whether the context already ends in a slash.

Flow: MVC page → corelayout → content fragment → shared scripts → document ready loader → page initializer → AJAX GET → JSON → DOM render. On mutation: validate form → build DTO → POST/PUT/DELETE → success callback → refresh affected table; error callback → preserve inputs and report failure.

## 3. Shared layout and fragments
`corelayout.html` sets RTL and dynamic language, includes CSS, header, sidebar, main content and script slots. The modal inclusion is commented out; do not assume a shared modal exists in the DOM. `core_left_sidebar.html` is present but corelayout directly includes `core_sidebar`. Inspect the actual fragment chain. Load jQuery before Bootstrap plugins and custom scripts. Keep scripts loaded once; avoid duplicate event registration.

```html
<!DOCTYPE html>
<html xmlns:th="http://www.thymeleaf.org"
      xmlns:layout="http://www.ultraq.net.nz/thymeleaf/layout"
      th:attr="lang=${currentLang}"
      lang="ar" dir="rtl">
<head>	
	<!-- ################################################################################# -->
	<th:block th:replace="shared/core_css :: core_css"></th:block>
	<th:block th:replace="shared/core_css :: core_dt_css"></th:block>
	<th:block th:replace="shared/core_css :: itehs_css"></th:block>
	
	<!-- ################################################################################# -->
</head>
<body>
	
	<!-- ################################################################################# -->
	<th:block th:replace="shared/core_header :: itehs_header"></th:block>
	<!-- ################################################################################# -->
	
	<!-- ################################################################################# -->
	<div id="wrap">
		<th:block th:replace="shared/core_sidebar :: itehs_sidebar"></th:block>
		<div id="main">
			<div layout:fragment="content">
      			
      		</div>
		</div>
	</div>
	<!-- ################################################################################# -->
	
	<!-- ################################################################################# -->
<!--	<th:block th:replace="shared/core_modal :: itehs_modal"></th:block> -->
	<th:block th:replace="shared/core_js :: core_js"></th:block>
	<th:block th:replace="shared/core_js :: core_dt_js"></th:block>
	 <th:block th:replace="shared/core_js :: core_utils_js"></th:block>
	 <th:block th:replace="shared/core_js :: ie11_js"></th:block>
	<th:block th:replace="shared/core_js :: itehs_js"></th:block>
	
	<!-- ################################################################################# -->
	
	
	<!-- ################################################################################# -->
    <!-- Page-level scripts slot -->
    <div layout:fragment="script">
    	
    </div>
 	<!-- ################################################################################# -->
	
	
</body>

</html>
```

### core_css.html

```html
<th:block th:fragment="itehs_css">
<link rel="stylesheet" th:href="@{/kng/itehs/css/itehs_1_body.css}">
<link rel="stylesheet" th:href="@{/kng/itehs/css/itehs_2_header.css}">
<link rel="stylesheet" th:href="@{/kng/itehs/css/itehs_3_layout.css}">
<link rel="stylesheet" th:href="@{/kng/itehs/css/itehs_4_sys_select.css}">
<link rel="stylesheet" th:href="@{/kng/itehs/css/itehs_5_sidebar.css}">
<link rel="stylesheet" th:href="@{/kng/itehs/css/itehs_6_pages.css}">
<link rel="stylesheet" th:href="@{/kng/itehs/css/itehs_7_tabs.css}">
<link rel="stylesheet" th:href="@{/kng/itehs/css/itehs_8_st_crd.css}">
<link rel="stylesheet" th:href="@{/kng/itehs/css/itehs_9_forms.css}">
<link rel="stylesheet" th:href="@{/kng/itehs/css/itehs_10_buttons.css}">
<link rel="stylesheet" th:href="@{/kng/itehs/css/itehs_11_tables.css}">
<link rel="stylesheet" th:href="@{/kng/itehs/css/itehs_12_badges.css}">
<link rel="stylesheet" th:href="@{/kng/itehs/css/itehs_13_alerts.css}">
<link rel="stylesheet" th:href="@{/kng/itehs/css/itehs_14_sec_hdr.css}">
<link rel="stylesheet" th:href="@{/kng/itehs/css/itehs_15_srch_rslt.css}">
<link rel="stylesheet" th:href="@{/kng/itehs/css/itehs_16_mntr_tmlne.css}">
<link rel="stylesheet" th:href="@{/kng/itehs/css/itehs_17_usr_mgmt.css}">
<link rel="stylesheet" th:href="@{/kng/itehs/css/itehs_18_scr_br.css}">
<link rel="stylesheet" th:href="@{/kng/itehs/css/itehs_19_br_chrt.css}">
<link rel="stylesheet" th:href="@{/kng/itehs/css/itehs_20_lv_rm.css}">
<link rel="stylesheet" th:href="@{/kng/itehs/css/itehs_21_progs.css}">
<link rel="stylesheet" th:href="@{/kng/itehs/css/itehs_22_modal.css}">
<link rel="stylesheet" th:href="@{/kng/itehs/css/itehs_23_archieve.css}">
<link rel="stylesheet" th:href="@{/kng/itehs/css/itehs_24_toggle_crd.css}">
<link rel="stylesheet" th:href="@{/kng/itehs/css/itehs_25_calc_box.css}">
<link rel="stylesheet" th:href="@{/kng/itehs/css/itehs_26_dots.css}">
<link rel="stylesheet" th:href="@{/kng/itehs/css/itehs_27_sct_pnl_itms.css}">
<link rel="stylesheet" th:href="@{/kng/itehs/css/itehs_28_toast.css}">
<link rel="stylesheet" th:href="@{/kng/itehs/css/modals/itehs_modals.css}">
<link rel="stylesheet" th:href="@{/kng/itehs/css/itehs_css/itehs_app_tab.css}">
<!--<link rel="stylesheet" th:href="@{/kng/itehs/css/itehs.css}">-->
<th:block th:fragment="core_css">
<link rel="stylesheet" th:href="@{/kng/legacy/bootstrap-3.3.7/dist/css/bootstrap.min.css}">
<link rel="stylesheet" th:href="@{/kng/legacy/font-awesome-4.7.0/css/font-awesome.min.css}">
<link rel="stylesheet" th:href="@{/kng/legacy/jquery/jquery-ui-1.12.1.min.css}">
<link rel="stylesheet" th:href="@{/kng/legacy/jquery/ui-autocomplete.css}">
<link rel="stylesheet" th:href="@{/kng/legacy/custom/rela_custom_css/rela_custom.css}">
<link rel="stylesheet" th:href="@{/kng/legacy/custom/rela_custom_css/mepi_form_filter.css}">
<link rel="stylesheet" th:href="@{/kng/legacy/custom/rela_custom_css/chart_related.css}">
<link rel="stylesheet" th:href="@{/kng/legacy/bootstrap-datepicker/css/bootstrap-datepicker3.min.css}">
<link rel="stylesheet" th:href="@{/kng/legacy/custom/fontcustomstyle/fontcustomstyle.css}">
<link rel="stylesheet" th:href="@{/kng/legacy/custom/fontcustomstyle/customstyle.css}">
<link rel="stylesheet" th:href="@{/kng/legacy/custom/modal_msgs/modal_msgs_css/modal_custom_center.css}">
<link rel="stylesheet" th:href="@{/kng/legacy/custom/modal_msgs/modal_msgs_css/msg_modal.css}">
<link rel="stylesheet" th:href="@{/kng/medas/appo/css/appo_modal.css}">
<th:block th:fragment="core_dt_css">
<link rel="stylesheet" th:href="@{/kng/legacy/DataTables/css/jquery.dataTables.min.css}">
<link rel="stylesheet" th:href="@{/kng/legacy/DataTables/css/dataTables.bootstrap.min.css}">
<link rel="stylesheet" th:href="@{/kng/legacy/DataTables/css/buttons.bootstrap.min.css}">
<link rel="stylesheet" th:href="@{/kng/legacy/DataTables/css/responsive.bootstrap.min.css}">
<th:block th:fragment="core_custom_css">
<link rel="stylesheet" th:href="@{/kng/legacy/custom/rela_custom_css/hline.css}">
<link rel="stylesheet" th:href="@{/kng/legacy/custom/rela_custom_css/kng_header_title.css}">
<link rel="stylesheet" th:href="@{/kng/legacy/custom/rela_custom_css/sidebar_scroll_hide.css}">
<link rel="stylesheet" th:href="@{/kng/legacy/custom/rela_custom_css/small_box_legacy.css}">
<link rel="stylesheet" th:href="@{/kng/legacy/custom/rela_custom_css/doctor_dash_legacy.css}">
<th:block th:fragment="brt_custom_css">
<link rel="stylesheet" th:href="@{/kng/brtjs/medas_custom_css/medas_custom.css}">
<link rel="stylesheet" th:href="@{/kng/brtjs/brt_custom_css/brt_custom.css}">
<th:block th:fragment="appo_css">
<link rel="stylesheet" th:href="@{/kng/medas/appo/css/appo_slots.css}">
<link rel="stylesheet" th:href="@{/kng/medas/appo/css/appo_cmn_dtls.css}">
<th:block th:fragment="sso_css">
<link rel="stylesheet" th:href="@{/kng/sso/css/sso.css}">
```

### core_header.html

```html
<th:block th:fragment="itehs_header">
<th:block th:fragment="core_header">
<img th:src="@{/kng/legacy/imgs/topLogo.png}"
<img th:src="@{'http://10.201.53.27/files/photo/' + ${hrFamilyDto_list.get(0).militaryId} + '.jpg'}"
```

### core_js.html

```html
<th:block th:fragment="ie11_js">
<script type="text/javascript" th:src="@{/kng/ie11_utils/js/ie11_utils.js}"></script>
<th:block th:fragment="itehs_js">
<script type="text/javascript" th:src="@{/kng/itehs/js/itehs_1_clock.js}"></script>
<script type="text/javascript" th:src="@{/kng/itehs/js/itehs_2_nav.js}"></script>
<script type="text/javascript" th:src="@{/kng/itehs/js/itehs_3_sys_selector.js}"></script>
<script type="text/javascript" th:src="@{/kng/itehs/js/itehs_4_search.js}"></script>
<script type="text/javascript" th:src="@{/kng/itehs/js/itehs_5_monitor.js}"></script>
<script type="text/javascript" th:src="@{/kng/itehs/js/itehs_6_usr_mgmt.js}"></script>
<script type="text/javascript" th:src="@{/kng/itehs/js/itehs_7_usr_mgmt_dps.js}"></script>
<script type="text/javascript" th:src="@{/kng/itehs/js/itehs_8_tests.js}"></script>
<script type="text/javascript" th:src="@{/kng/itehs/js/itehs_9_rprt_gen.js}"></script>
<script type="text/javascript" th:src="@{/kng/itehs/js/itehs_10_man_dv_rd.js}"></script>
<script type="text/javascript" th:src="@{/kng/itehs/js/itehs_11_dyna_dash.js}"></script>
<script type="text/javascript" th:src="@{/kng/itehs/js/itehs_12_iss_sys.js}"></script>
<script type="text/javascript" th:src="@{/kng/itehs/js/custom/itehs_loaders.js}"></script>
<script type="text/javascript" th:src="@{/kng/itehs/js/custom/itehs_as_tab_as.js}"></script>
<script type="text/javascript" th:src="@{/kng/itehs/js/custom/itehs_as_tab_ms.js}"></script>
<script type="text/javascript" th:src="@{/kng/itehs/js/custom/itehs_as_tab_sub_ms.js}"></script>
<script type="text/javascript" th:src="@{/kng/itehs/js/custom/itehs_as_tab_sub_opt.js}"></script>
<script type="text/javascript" th:src="@{/kng/itehs/js/custom/itehs_as_tab_us.js}"></script>
<script type="text/javascript" th:src="@{/kng/itehs/js/custom/itehs_as_tab_ps.js}"></script>
<script type="text/javascript" th:src="@{/kng/itehs/js/custom/itehs_as_tab_rs.js}"></script>
<script type="text/javascript" th:src="@{/kng/itehs/js/custom/itehs_as_tab_sub_rs.js}"></script>
<script type="text/javascript" th:src="@{/kng/itehs/js/custom/itehs_as_tab_ts.js}"></script>
<script type="text/javascript" th:src="@{/kng/itehs/js/custom/itehs_as_tab_tc.js}"></script>
<script type="text/javascript" th:src="@{/kng/itehs/js/custom/itehs_dash.js}"></script>
<script type="text/javascript" th:src="@{/kng/itehs/js/custom/itehs_gs.js}"></script>
<script type="text/javascript" th:src="@{/kng/itehs/js/custom/itehs_usr_mntr.js}"></script>
<script type="text/javascript" th:src="@{/kng/itehs/js/custom/itehs_usr_mng.js}"></script>
<script type="text/javascript" th:src="@{/kng/itehs/js/custom/itehs_ti_bugs.js}"></script>
<script type="text/javascript" th:src="@{/kng/itehs/js/custom/itehs_as.js}"></script>
<script type="text/javascript" th:src="@{/kng/itehs/js/custom/itehs_dt_fnc_call.js}"></script>
<script type="text/javascript" th:src="@{/kng/itehs/js/custom/itehs_AppSetup_edit.js}"></script>
<script type="text/javascript" th:src="@{/kng/itehs/js/custom/itehs_ModuleSetup_edit.js}"></script>
<script type="text/javascript" th:src="@{/kng/itehs/js/custom/itehs_PrivSetup_edit.js}"></script>
<script type="text/javascript" th:src="@{/kng/itehs/js/custom/itehs_ReportSetup_edit.js}"></script>
<script type="text/javascript" th:src="@{/kng/itehs/js/custom/itehs_SubModuleSetup_edit.js}"></script>
<script type="text/javascript" th:src="@{/kng/itehs/js/custom/itehs_SubReportSetup_edit.js}"></script>
<script type="text/javascript" th:src="@{/kng/itehs/js/custom/itehs_TemplateConfigSetup_edit.js}"></script>
<script type="text/javascript" th:src="@{/kng/itehs/js/custom/itehs_TemplateSetup_edit.js}"></script>
<script type="text/javascript" th:src="@{/kng/itehs/js/custom/itehs_UserSetup_edit.js}"></script>
<script type="text/javascript" th:src="@{/kng/itehs/js/custom/rest/itehs_rest.js}"></script>
<script type="text/javascript" th:src="@{/kng/itehs/js/custom/userManage/userManage.js}"></script>
<th:block th:fragment="core_js">
<script type="text/javascript" th:src="@{/kng/legacy/jquery/jquery-1.12.4.min.js}"></script>
<script type="text/javascript" th:src="@{/kng/legacy/jquery/jquery-ui-1.12.1.min.js}"></script>
<script type="text/javascript" th:src="@{/kng/legacy/bootstrap-3.3.7/dist/js/bootstrap.min.js}"></script>
<script type="text/javascript" th:src="@{/kng/legacy/bootstrap-datepicker/js/bootstrap-datepicker.min.js}"></script>
<script type="text/javascript" th:src="@{/kng/legacy/custom/rela_custom_js/rela_custom.js}"></script>
<script type="text/javascript" th:src="@{/kng/legacy/custom/rela_custom_js/tabs_custom.js}"></script>
<script type="text/javascript" th:src="@{/kng/legacy/custom/rela_custom_js/wind_func_call.js}"></script>
<script type="text/javascript" th:src="@{/kng/legacy/custom/utilities/cancelModalListener.js}"></script>
<script type="text/javascript" th:src="@{/kng/legacy/custom/utilities/deleteModalListener.js}"></script>
<script type="text/javascript" th:src="@{/kng/legacy/custom/utilities/toastManager.js}"></script>
<th:block th:fragment="core_dt_js">
<script th:src="@{/kng/legacy/DataTables/js/jquery.dataTables.min.js}"></script>
<script th:src="@{/kng/legacy/DataTables/js/dataTables.bootstrap.min.js}"></script>
<script th:src="@{/kng/legacy/DataTables/js/dataTables.buttons.min.js}"></script>
<script th:src="@{/kng/legacy/DataTables/js/buttons.bootstrap.min.js}"></script>
<script th:src="@{/kng/legacy/DataTables/js/buttons.html5.min.js}"></script>
<script th:src="@{/kng/legacy/DataTables/js/buttons.print.min.js}"></script>
<script th:src="@{/kng/legacy/DataTables/js/buttons.colVis.js}"></script>
<script th:src="@{/kng/legacy/DataTables/js/jszip.min.js}"></script>
<script th:src="@{/kng/legacy/DataTables/js/pdfmake.min.js}"></script>
<script th:src="@{/kng/legacy/DataTables/js/vfs_fonts.js}"></script>
<script th:src="@{/kng/legacy/DataTables/js/dataTables.responsive.min.js}"></script>
<script th:src="@{/kng/legacy/DataTables/js/responsive.bootstrap.min.js}"></script>
<th:block th:fragment="core_charts_js">
<script th:src="@{/kng/legacy/charts-2.9.4/js/polyfill.min.js}"></script>
<script th:src="@{/kng/legacy/charts-2.9.4/js/es6-promise.auto.min.js}"></script>
<script th:src="@{/kng/legacy/charts-2.9.4/js/fetch.min.js}"></script>
<script th:src="@{/kng/legacy/charts-2.9.4/js/moment.min.js}"></script>
<script th:src="@{/kng/legacy/charts-2.9.4/js/chart.min.js}"></script>
<script th:src="@{/kng/legacy/charts-2.9.4/js/chartjs-plugin-datalabels.min.js}"></script>
<script th:src="@{/kng/custom_chart_fncs/bar_line_chart_legacy.js}"></script>
<script th:src="@{/kng/custom_chart_fncs/bubble_chart_legacy.js}"></script>
<script th:src="@{/kng/custom_chart_fncs/doughnut_chart_legacy.js}"></script>
<script th:src="@{/kng/custom_chart_fncs/horizontal_bar_chart_legacy.js}"></script>
<script th:src="@{/kng/custom_chart_fncs/line_chart_legacy.js}"></script>
<script th:src="@{/kng/custom_chart_fncs/pie_chart_legacy.js}"></script>
<script th:src="@{/kng/custom_chart_fncs/polar_area_chart_legacy.js}"></script>
<script th:src="@{/kng/custom_chart_fncs/radar_chart_legacy.js}"></script>
<script th:src="@{/kng/custom_chart_fncs/scatter_chart_legacy.js}"></script>
<script th:src="@{/kng/custom_chart_fncs/vertical_bar_chart_legacy.js}"></script>
<th:block th:fragment="core_utils_js">
<script th:src="@{/kng/data_table_fncs/dataTableCreator_legacy.js}"></script>
<script th:src="@{/kng/general_utils_fncs/global_state.js}"></script>
<script th:src="@{/kng/general_utils_fncs/general_utils_fncs.js}"></script>
<script th:src="@{/kng/general_utils_fncs/toggle_header_fncs.js}"></script>
<script th:src="@{/kng/pat_mrd_legacy.js}"></script>
<script th:src="@{/kng/legacy/custom/utilities/cancelModalListener.js}"></script>
<script th:src="@{/kng/legacy/custom/utilities/deleteModalListener.js}"></script>
<script th:src="@{/kng/legacy/custom/utilities/toastModalListener.js}"></script>
<th:block th:fragment="brt_utils_js">
<script th:src="@{/kng/brtjs/coreReportData.js}"></script>
<script th:src="@{/kng/brtjs/coreReportBuilder.js}"></script>
<script th:src="@{/kng/brtjs/coreReportModuleWiseBuilder.js}"></script>
<script th:src="@{/kng/brtjs/es.js}"></script> <!-- done -->
<script th:src="@{/kng/brtjs/mul.js}"></script> <!-- done -->
<script th:src="@{/kng/brtjs/xray.js}"></script> <!-- done -->
<script th:src="@{/kng/brtjs/lab.js}"></script> <!-- done -->
<script th:src="@{/kng/brtjs/klpcollectedcount.js}"></script> <!-- done -->
<script th:src="@{/kng/brtjs/klpaccessedcount.js}"></script> <!-- done -->
<script th:src="@{/kng/brtjs/lpcpr.js}"></script>	<!-- done -->
<script th:src="@{/kng/brtjs/pvbddr.js}"></script>	<!-- done -->
<script th:src="@{/kng/brtjs/cpd.js}"></script>	<!-- done -->
<script th:src="@{/kng/brtjs/pmvps.js}"></script>	<!-- done -->
<script th:src="@{/kng/brtjs/pyvps.js}"></script>	<!-- done -->
<script th:src="@{/kng/brtjs/procmvps.js}"></script>	<!-- done -->
<script th:src="@{/kng/brtjs/procyvps.js}"></script>	<!-- done -->
<script th:src="@{/kng/brtjs/pvcbpdw.js}"></script>	<!-- done -->
<script th:src="@{/kng/brtjs/sv.js}"></script>	<!-- done -->
<script th:src="@{/kng/brtjs/pc.js}"></script>	<!-- done -->
<script th:src="@{/kng/brtjs/vc.js}"></script>	<!-- done -->
<script th:src="@{/kng/brtjs/pvoscf.js}"></script> <!-- done -->
<script th:src="@{/kng/brtjs/mscw.js}"></script> <!-- done -->
<script th:src="@{/kng/brtjs/mbkp.js}"></script> <!-- done -->
<script th:src="@{/kng/brtjs/pitdr.js}"></script> <!-- done -->
<script th:src="@{/kng/brtjs/pvh.js}"></script> <!-- done -->
<script th:src="@{/kng/brtjs/phavoscf.js}"></script> <!-- done -->
<script th:src="@{/kng/brtjs/mrt.js}"></script> <!-- done -->
<script th:src="@{/kng/brtjs/ptit.js}"></script> <!-- done -->
<script th:src="@{/kng/brtjs/tsiacr.js}"></script> <!-- done -->
<script th:src="@{/kng/brtjs/slbdsr.js}"></script> <!-- done -->
<script th:src="@{/kng/brtjs/slsr.js}"></script> <!-- done -->
<script th:src="@{/kng/brtjs/edbd.js}"></script> <!-- done -->
<th:block th:fragment="appo_js">
<script th:src="@{/kng/medas/appo/js/appoForm.js}"></script>
<script th:src="@{/kng/medas/appo/js/appoModal.js}"></script>
<script th:src="@{/kng/medas/appo/js/appoSearch.js}"></script>
<th:block th:fragment="sso_js">
<script th:src="@{/kng/sso/js/sso.js}"></script>
```

### core_left_sidebar.html

```html
<th:block th:fragment="core_left_sidebar">
```

### core_modal.html

```html
<th:block th:fragment="itehs_modal">
```

### core_sidebar.html

```html
<th:block th:fragment="itehs_sidebar">
th:href="@{'/' + ${s.urlLink}}">
<!-- th:href="@{${s.urlLink}}" -->
<th:block th:fragment="itehs_sidebar_original">
```

## 4. Page and fragment inventory
Each page should decorate corelayout, use a content fragment, and include page-specific scripts only when necessary. Keep form, table and tab fragments separate. The following inventory records actual fragment declarations and composition references.

### `itehs_AppSetup.html`

```html
layout:decorate="~{corelayout}">
<div layout:fragment="content">
<div th:replace="itehs/appSetup/appMain :: appMain"></div>
<th:block layout:fragment="script">
<script th:src="@{/kng/itehs/js/custom/itehs_AppSetup_edit.js}"></script>
```

### `itehs_ModuleSetup.html`

```html
layout:decorate="~{corelayout}">
<div layout:fragment="content">
<div th:replace="itehs/moduleSetup/moduleMain :: moduleMain"></div>
<div layout:fragment="script">
<script th:src="@{/kng/itehs/js/custom/itehs_ModuleSetup_edit.js}"></script>
<script th:src="@{/kng/itehs/js/custom/itehs_SubModuleSetup_edit.js}"></script>
```

### `itehs_PrivilegeSetup.html`

```html
layout:decorate="~{corelayout}">
<div layout:fragment="content">
<div th:replace="itehs/privSetup/privMain :: privMain"></div>
<div layout:fragment="script">
<script th:src="@{/kng/itehs/js/custom/itehs_PrivSetup_edit.js}"></script>
```

### `itehs_ReportSetup.html`

```html
layout:decorate="~{corelayout}">
<div layout:fragment="content">
<div th:replace="itehs/reportSetup/reportMain :: reportMain"></div>
<div layout:fragment="script">
<script th:src="@{/kng/itehs/js/custom/itehs_ModuleSetup_edit.js}"></script>
<script th:src="@{/kng/itehs/js/custom/itehs_SubModuleSetup_edit.js}"></script>
```

### `itehs_TemplateSetup.html`

```html
layout:decorate="~{corelayout}">
<div layout:fragment="content">
<div th:replace="itehs/templateSetup/templateMain :: templateMain"></div>
<div layout:fragment="script">
<script th:src="@{/kng/itehs/js/custom/itehs_TemplateSetup_edit.js}"></script>
<script th:src="@{/kng/itehs/js/custom/itehs_TemplateConfigSetup_edit.js}"></script>
```

### `itehs_UserSetup.html`

```html
layout:decorate="~{corelayout}">
<div layout:fragment="content">
<div th:replace="itehs/userSetup/userMain :: userMain"></div>
<div layout:fragment="script">
<script th:src="@{/kng/itehs/js/custom/itehs_UserSetup_edit.js}"></script>
```

### `itehs/appSetup/ITEHS_appListTabs.html`

```html
<div th:fragment="ITEHS_appListTabs">
```

### `itehs/appSetup/ITEHS_app_form.html`

```html
<div th:fragment="ITEHS_app_form">
```

### `itehs/appSetup/ITEHS_app_tab.html`

```html
<div th:fragment="ITEHS_app_tab">
<div th:replace="itehs/appSetup/ITEHS_app_form :: ITEHS_app_form"></div>
<div th:replace="itehs/appSetup/ITEHS_app_table :: ITEHS_app_table"></div>
```

### `itehs/appSetup/ITEHS_app_table.html`

```html
<div th:fragment="ITEHS_app_table">
```

### `itehs/appSetup/ITEHS_module_form.html`

```html
<div th:fragment="ITEHS_module_form">
```

### `itehs/appSetup/ITEHS_module_tab.html`

```html
<div th:fragment="ITEHS_module_tab">
<div th:replace="itehs/appSetup/ITEHS_module_form :: ITEHS_module_form"></div>
<div th:replace="itehs/appSetup/ITEHS_module_table :: ITEHS_module_table"></div>
<div th:replace="itehs/appSetup/ITEHS_sub_module_form :: ITEHS_sub_module_form"></div>
<div th:replace="itehs/appSetup/ITEHS_sub_module_table :: ITEHS_sub_module_table"></div>
<div th:replace="itehs/appSetup/ITEHS_sub_option_form :: ITEHS_sub_option_form"></div>
<div th:replace="itehs/appSetup/ITEHS_sub_option_table :: ITEHS_sub_option_table"></div>
```

### `itehs/appSetup/ITEHS_module_table.html`

```html
<div th:fragment="ITEHS_module_table">
```

### `itehs/appSetup/ITEHS_off_setup_form.html`

```html
<div th:fragment="ITEHS_off_setup_form">
```

### `itehs/appSetup/ITEHS_off_setup_tab.html`

```html
<div th:fragment="ITEHS_off_setup_tab">
<div th:replace="itehs/appSetup/ITEHS_off_setup_form :: ITEHS_off_setup_form"></div>
<div th:replace="itehs/appSetup/ITEHS_off_setup_table :: ITEHS_off_setup_table"></div>
<!--<div th:replace="itehs/appSetup/ITEHS_temp_config_form :: ITEHS_temp_config_form"></div>
<div th:replace="itehs/appSetup/ITEHS_temp_config_table :: ITEHS_temp_config_table"></div>
```

### `itehs/appSetup/ITEHS_off_setup_table.html`

```html
<div th:fragment="ITEHS_off_setup_table">
```

### `itehs/appSetup/ITEHS_priv_setup_form.html`

```html
<div th:fragment="ITEHS_priv_setup_form">
```

### `itehs/appSetup/ITEHS_priv_setup_tab.html`

```html
<div th:fragment="ITEHS_priv_setup_tab">
<div th:replace="itehs/appSetup/ITEHS_priv_setup_form :: ITEHS_priv_setup_form"></div>
<div th:replace="itehs/appSetup/ITEHS_priv_setup_table :: ITEHS_priv_setup_table"></div>
```

### `itehs/appSetup/ITEHS_priv_setup_table.html`

```html
<div th:fragment="ITEHS_priv_setup_table">
```

### `itehs/appSetup/ITEHS_report_form.html`

```html
<div th:fragment="ITEHS_report_form">
```

### `itehs/appSetup/ITEHS_report_tab.html`

```html
<div th:fragment="ITEHS_report_tab">
<div th:replace="itehs/appSetup/ITEHS_report_form :: ITEHS_report_form"></div>
<div th:replace="itehs/appSetup/ITEHS_report_table :: ITEHS_report_table"></div>
<div th:replace="itehs/appSetup/ITEHS_sub_report_form :: ITEHS_sub_report_form"></div>
<div th:replace="itehs/appSetup/ITEHS_sub_report_table :: ITEHS_sub_report_table"></div>
```

### `itehs/appSetup/ITEHS_report_table.html`

```html
<div th:fragment="ITEHS_report_table">
```

### `itehs/appSetup/ITEHS_sub_module_form.html`

```html
<div th:fragment="ITEHS_sub_module_form">
```

### `itehs/appSetup/ITEHS_sub_module_table.html`

```html
<div th:fragment="ITEHS_sub_module_table">
```

### `itehs/appSetup/ITEHS_sub_option_form.html`

```html
<div th:fragment="ITEHS_sub_option_form">
```

### `itehs/appSetup/ITEHS_sub_option_table.html`

```html
<div th:fragment="ITEHS_sub_option_table">
```

### `itehs/appSetup/ITEHS_sub_report_form.html`

```html
<div th:fragment="ITEHS_sub_report_form">
```

### `itehs/appSetup/ITEHS_sub_report_table.html`

```html
<div th:fragment="ITEHS_sub_report_table">
```

### `itehs/appSetup/ITEHS_temp_config_form.html`

```html
<div th:fragment="ITEHS_temp_config_form">
```

### `itehs/appSetup/ITEHS_temp_config_table.html`

```html
<div th:fragment="ITEHS_temp_config_table">
```

### `itehs/appSetup/ITEHS_temp_setup_form.html`

```html
<div th:fragment="ITEHS_temp_setup_form">
```

### `itehs/appSetup/ITEHS_temp_setup_tab.html`

```html
<div th:fragment="ITEHS_temp_setup_tab">
<div th:replace="itehs/appSetup/ITEHS_temp_setup_form :: ITEHS_temp_setup_form"></div>
<div th:replace="itehs/appSetup/ITEHS_temp_setup_table :: ITEHS_temp_setup_table"></div>
<div th:replace="itehs/appSetup/ITEHS_temp_config_form :: ITEHS_temp_config_form"></div>
<div th:replace="itehs/appSetup/ITEHS_temp_config_table :: ITEHS_temp_config_table"></div>
```

### `itehs/appSetup/ITEHS_temp_setup_table.html`

```html
<div th:fragment="ITEHS_temp_setup_table">
```

### `itehs/appSetup/ITEHS_user_setup_form.html`

```html
<div th:fragment="ITEHS_user_setup_form">
```

### `itehs/appSetup/ITEHS_user_setup_tab.html`

```html
<div th:fragment="ITEHS_user_setup_tab">
<div th:replace="itehs/appSetup/ITEHS_user_setup_form :: ITEHS_user_setup_form"></div>
<div th:replace="itehs/appSetup/ITEHS_user_setup_table :: ITEHS_user_setup_table"></div>
```

### `itehs/appSetup/ITEHS_user_setup_table.html`

```html
<div th:fragment="ITEHS_user_setup_table">
```

### `itehs/appSetup/appMain.html`

```html
<div th:fragment="appMain">
<div th:replace="itehs/cmn/cmn_title :: cmn_title"></div>
<div th:replace="itehs/appSetup/ITEHS_appListTabs :: ITEHS_appListTabs"></div>
<div th:replace="itehs/appSetup/ITEHS_app_tab :: ITEHS_app_tab"></div>
<div th:replace="itehs/appSetup/ITEHS_module_tab :: ITEHS_module_tab"></div>
<div th:replace="itehs/appSetup/ITEHS_user_setup_tab :: ITEHS_user_setup_tab"></div>
<div th:replace="itehs/appSetup/ITEHS_priv_setup_tab :: ITEHS_priv_setup_tab"></div>
<div th:replace="itehs/appSetup/ITEHS_report_tab :: ITEHS_report_tab"></div>
<div th:replace="itehs/appSetup/ITEHS_temp_setup_tab :: ITEHS_temp_setup_tab"></div>
<div th:replace="itehs/appSetup/ITEHS_off_setup_tab :: ITEHS_off_setup_tab"></div>
<div th:replace="itehs/appSetup/appTable :: appTable"></div>
<div th:replace="itehs/appSetup/create_appSetup :: create_appSetup"></div>
<div th:replace="itehs/appSetup/edit_appSetup :: edit_appSetup"></div>
<th:block th:replace="itehs/cmn/modal/deleteModal :: deleteModal"></th:block>
```

### `itehs/appSetup/appTable.html`

```html
<div th:fragment="appTable">
```

### `itehs/appSetup/create_appSetup.html`

```html
<div th:fragment="create_appSetup">
```

### `itehs/appSetup/edit_appSetup.html`

```html
<div th:fragment="edit_appSetup">
```

### `itehs/cmn/cmn_title.html`

```html
<div th:fragment="cmn_title">
```

### `itehs/cmn/modal/deleteModal.html`

```html
<div th:fragment="deleteModal">
```

## 5. AJAX CRUD — canonical AppSetup implementation
The AppSetup tab script is an additional relevant file beyond the requested list. It is the clearest end-to-end reference. `ITEHS_AppSetupPage` resets page, keyword and status, reads page size and loads page zero. `ITEHS_saveAppSetup` reads the hidden app ID, validates required inputs, constructs a DTO with exact Java property names and dispatches create or update. It sends JSON.stringify(dto) with contentType application/json. On success it clears the form and reloads the table. Edit retrieves details and populates the existing form; cancel clears it. Soft delete is the default row action, distinct from hard delete. Do not remove a row until the server confirms success.

| Operation | HTTP | Relative endpoint |
|---|---|---|
| List page | GET | itehs_app_setup_rest/page?keyword=&status=&page=0&size=10 |
| Details | GET | itehs_app_setup_rest/details/{appId} |
| Create | POST | itehs_app_setup_rest/create |
| Update | PUT | itehs_app_setup_rest/update/{appId} |
| Soft delete | DELETE | itehs_app_setup_rest/delete_soft/{appId}?deletedBy=... |
| Hard delete | DELETE | itehs_app_setup_rest/delete/{appId} |

Use server validation as authority; client validation is for usability. Preserve CSRF/authentication conventions from target project; do not disable security to make AJAX work. Existing audit values are sourced from IE11_sso_logged_mid; recommended backend improvement is to derive identity from authenticated principal instead.

## 6. Pagination, filtering and rendering
Use server-side pagination, not client-side filtering of a single page. Maintain current page, keyword, status and page size as module-specific state. Search/status/page-size changes reset page to zero; next/previous retain filters. Encode keyword/status with encodeURIComponent. Response is Spring Page JSON: content (rows), totalPages, number (zero-based), totalElements and size. Render row number as page * size + index + 1. The AppSetup table has nine columns and empty/error rows span nine columns. Render escaped text using ITEHS_safeText or jQuery .text(); do not concatenate raw user input into HTML or event attributes. Use trusted numeric IDs for row actions. The pager disables boundary buttons and hides when only one page exists. After deletion, if the last row on a nonzero page disappears, reload the preceding valid page (recommended improvement). Debounce search and guard against stale AJAX responses if requests overlap. Do not initialize DataTables on a manually paginated table unless deliberately replacing the pagination architecture.

### Actual canonical script (source reference)

```javascript
// ###########################################################################################################################################
// ###########################################################################################################################################
/* APP SETUP */
// ###########################################################################################################################################
// ###########################################################################################################################################


// ###########################################################################################################################################
/* GLOBAL VARIABLES */

var ITEHS_appCurrentPage = 0;
var ITEHS_appCurrentSearch = "";
var ITEHS_appCurrentStatus = "";
var ITEHS_appPageSize = 10;

// ###########################################################################################################################################


// ###########################################################################################################################################
/* APP SETUP -> PAGE INITIALIZATION */

function ITEHS_AppSetupPage() {
	console.log("Initializing ITEHS App Setup Page...");

	ITEHS_appCurrentPage = 0;
	ITEHS_appCurrentSearch = "";
	ITEHS_appCurrentStatus = "";
	ITEHS_appPageSize = parseInt($("#itehs-app-page-size").val(), 10) || 10;

	ITEHS_loadAppSetupTable(0);
}

// ###########################################################################################################################################


// ###########################################################################################################################################
/* APP SETUP -> CREATE / UPDATE */

function ITEHS_saveAppSetup() {
	var appId = $("#itehs-app-id").val();

	if (!ITEHS_validateAppSetupForm()) {
		return;
	}

	var dto =
	{
		appName: $.trim($("#itehs-app-name").val()),
		appCode: $.trim($("#itehs-app-code").val()),
		appTitleEn: $.trim($("#itehs-app-title-en").val()),
		appTitleAr: $.trim($("#itehs-app-title-ar").val()),
		appDescription: $.trim($("#itehs-app-description").val()),
		colorCode: $.trim($("#itehs-app-color-code").val()),
		emojiCode: $.trim($("#itehs-app-emoji-code").val()),
		orderNo: $("#itehs-app-order-no").val(),
		status: $("#itehs-app-status").val(),
		displayStatus: $("#itehs-app-display-status").val(),
		createdBy: IE11_sso_logged_mid,
		updatedBy: IE11_sso_logged_mid
	};

	console.log("APP SETUP DTO:");
	console.log(dto);

	if (appId === null || appId === undefined || appId === "") {
		ITEHS_createAppSetup(dto);
	}
	else {
		dto.appId = appId;

		ITEHS_updateAppSetup(appId, dto);
	}
}

// ###########################################################################################################################################


// ###########################################################################################################################################
/* APP SETUP -> VALIDATION */

function ITEHS_validateAppSetupForm() {
	var appName = $.trim($("#itehs-app-name").val());
	var appCode = $.trim($("#itehs-app-code").val());
	var appTitleEn = $.trim($("#itehs-app-title-en").val());
	var appTitleAr = $.trim($("#itehs-app-title-ar").val());
	var orderNo = $.trim($("#itehs-app-order-no").val());

	if (appName === "") {
		alert("Please enter Application / WAR Name.");
		$("#itehs-app-name").focus();
		return false;
	}

	if (appCode === "") {
		alert("Please enter Application Code.");
		$("#itehs-app-code").focus();
		return false;
	}

	if (appTitleEn === "") {
		alert("Please enter English Title.");
		$("#itehs-app-title-en").focus();
		return false;
	}

	if (appTitleAr === "") {
		alert("Please enter Arabic Title.");
		$("#itehs-app-title-ar").focus();
		return false;
	}

	if (orderNo === "") {
		alert("Please enter Display Order.");
		$("#itehs-app-order-no").focus();
		return false;
	}

	if (parseInt(orderNo, 10) <= 0) {
		alert("Display Order must be greater than zero.");
		$("#itehs-app-order-no").focus();
		return false;
	}

	return true;
}

// ###########################################################################################################################################


// ###########################################################################################################################################
/* APP SETUP -> POST */

function ITEHS_createAppSetup(dto) {
	$.ajax(
		{
			url: IE11_contextPath + "itehs_app_setup_rest/create",

			type: "POST",

			contentType: "application/json",

			data: JSON.stringify(dto),

			success: function(response) {
				alert("Application Added Successfully.");

				ITEHS_clearAppSetupForm();

				ITEHS_loadAppSetupTable(0);
			},

			error: function(xhr) {
				console.log("======================================");
				console.log("APP SETUP -> CREATE ERROR");
				console.log("Status : ", xhr.status);
				console.log("Response : ", xhr.responseText);
				console.log("======================================");

				ITEHS_handleAppSetupError(
					xhr,
					"Unable to save Application."
				);
			}
		});
}

// ###########################################################################################################################################


// ###########################################################################################################################################
/* APP SETUP -> PUT */

function ITEHS_updateAppSetup(appId, dto) {
	$.ajax(
		{
			url: IE11_contextPath
				+ "itehs_app_setup_rest/update/"
				+ appId,

			type: "PUT",

			contentType: "application/json",

			data: JSON.stringify(dto),

			success: function(response) {
				alert("Application Updated Successfully.");

				ITEHS_clearAppSetupForm();

				ITEHS_loadAppSetupTable(ITEHS_appCurrentPage);
			},

			error: function(xhr) {
				console.log("======================================");
				console.log("APP SETUP -> UPDATE ERROR");
				console.log("Status : ", xhr.status);
				console.log("Response : ", xhr.responseText);
				console.log("======================================");

				ITEHS_handleAppSetupError(
					xhr,
					"Unable to update Application."
				);
			}
		});
}

// ###########################################################################################################################################


// ###########################################################################################################################################
/* APP SETUP -> CLEAR FORM */

function ITEHS_clearAppSetupForm() {
	$("#itehs-app-id").val("");

	$("#itehs-app-name").val("");
	$("#itehs-app-code").val("");
	$("#itehs-app-title-en").val("");
	$("#itehs-app-title-ar").val("");
	$("#itehs-app-description").val("");
	$("#itehs-app-color-code").val("");
	$("#itehs-app-emoji-code").val("");
	$("#itehs-app-order-no").val("");

	$("#itehs-app-status").val("Y");
	$("#itehs-app-display-status").val("Y");

	$("#itehs-app-color-preview").css("background-color", "#ffffff");
	$("#itehs-app-emoji-preview").html("&#128187;");

	$("#itehs-app-form-title").html(
		"&#10133; إضافة تطبيق (Add Application)"
	);

	$("#itehs-app-save-btn").html(
		"&#10004; حفظ التطبيق (Save Application)"
	);

	$("#itehs-app-cancel-btn").hide();
}

// ###########################################################################################################################################


// ###########################################################################################################################################
/* APP SETUP -> CANCEL EDIT */

function ITEHS_cancelAppEdit() {
	ITEHS_clearAppSetupForm();
}

// ###########################################################################################################################################


// ###########################################################################################################################################
/* APP SETUP -> TABLE LOAD */

function ITEHS_loadAppSetupTable(page) {
	ITEHS_appCurrentPage = page;

	var keyword = ITEHS_appCurrentSearch;
	var status = ITEHS_appCurrentStatus;
	var size = ITEHS_appPageSize;

	var url =
		IE11_contextPath
		+ "itehs_app_setup_rest/page"
		+ "?keyword=" + encodeURIComponent(keyword)
		+ "&status=" + encodeURIComponent(status)
		+ "&page=" + page
		+ "&size=" + size;

	console.log("Loading AppSetup Page : " + page);

	$.ajax(
		{
			url: url,

			type: "GET",

			dataType: "json",

			success: function(response) {
				ITEHS_buildAppSetupTable(response.content);

				ITEHS_buildAppSetupPagination(
					response.totalPages,
					response.number
				);

				ITEHS_buildAppSetupPageInfo(response);
			},

			error: function(xhr) {
				console.log("======================================");
				console.log("APP SETUP -> TABLE LOAD ERROR");
				console.log(xhr);
				console.log("======================================");

				$("#itehs-app-tbody").html(
					"<tr>" +
					"<td class='nrec' colspan='9'>" +
					"Unable to load Applications." +
					"</td>" +
					"</tr>"
				);
			}
		});
}

// ###########################################################################################################################################


// ###########################################################################################################################################
/* APP SETUP -> BUILD TABLE */

function ITEHS_buildAppSetupTable(data)
{
	var html = "";

	if(data && data.length > 0)
	{
		$.each(
			data,
			function(index, item)
			{
				var rowNo =
					(ITEHS_appCurrentPage * ITEHS_appPageSize)
					+ index
					+ 1;


				/* ---------------------------------------------------------------------------------------- */
				/* APPLICATION STATUS                                                                       */
				/* ---------------------------------------------------------------------------------------- */

				var statusDisplay;

				if(item.status === "Y")
				{
					statusDisplay =
						"<span class=\"label itehs-status-label itehs-status-label-success\">"
						+ "نشط "
						+ "<small>(Active)</small>"
						+ "</span>";
				}
				else
				{
					statusDisplay =
						"<span class=\"label itehs-status-label itehs-status-label-default\">"
						+ "غير نشط "
						+ "<small>(Inactive)</small>"
						+ "</span>";
				}


				/* ---------------------------------------------------------------------------------------- */
				/* DISPLAY STATUS                                                                           */
				/* ---------------------------------------------------------------------------------------- */

				var displayStatusDisplay;

				if(item.displayStatus === "Y")
				{
					displayStatusDisplay =
						"<span class=\"label itehs-status-label itehs-status-label-success\">"
						+ "عرض "
						+ "<small>(Display)</small>"
						+ "</span>";
				}
				else
				{
					displayStatusDisplay =
						"<span class=\"label itehs-status-label itehs-status-label-default\">"
						+ "إخفاء "
						+ "<small>(Hide)</small>"
						+ "</span>";
				}


				/* ---------------------------------------------------------------------------------------- */
				/* EDIT BUTTON                                                                              */
				/* ---------------------------------------------------------------------------------------- */

				var editButton =
					"<button type=\"button\" "
					+ "class=\"btn btn-primary itehs-table-action-btn\" "
					+ "title=\"Edit Application\" "
					+ "onclick=\"ITEHS_editAppSetup("
					+ item.appId
					+ ")\">"

					+ "<i class=\"fa fa-pencil\" "
					+ "aria-hidden=\"true\"></i> "

					+ "تعديل "
					+ "<small>(Edit)</small>"

					+ "</button>";


				/* ---------------------------------------------------------------------------------------- */
				/* SOFT DELETE BUTTON                                                                       */
				/* ---------------------------------------------------------------------------------------- */

				var deleteButton =
					"<button type=\"button\" "
					+ "class=\"btn btn-danger itehs-table-action-btn\" "
					+ "title=\"Delete Application\" "
					+ "onclick=\"ITEHS_deleteAppSetup_SOFT("
					+ item.appId
					+ ")\">"

					+ "<i class=\"fa fa-trash\" "
					+ "aria-hidden=\"true\"></i> "

					+ "حذف "
					+ "<small>(Delete)</small>"

					+ "</button>";


				/* ---------------------------------------------------------------------------------------- */
				/* FINAL TABLE ROW -> EXACTLY 9 COLUMNS                                                     */
				/* ---------------------------------------------------------------------------------------- */

				html +=
					"<tr>"


					/* 1. ROW NUMBER */
					+ "<td class=\"text-center\">"
					+ rowNo
					+ "</td>"


					/* 2. APPLICATION NAME */
					+ "<td>"
					+ ITEHS_safeText(item.appName)
					+ "</td>"


					/* 3. APPLICATION CODE */
					+ "<td>"
					+ ITEHS_safeText(item.appCode)
					+ "</td>"


					/* 4. APPLICATION TITLE ENGLISH */
					+ "<td>"
					+ ITEHS_safeText(item.appTitleEn)
					+ "</td>"


					/* 5. APPLICATION TITLE ARABIC */
					+ "<td>"
					+ ITEHS_safeText(item.appTitleAr)
					+ "</td>"


					/* 6. STATUS */
					+ "<td class=\"text-center\">"
					+ statusDisplay
					+ "</td>"


					/* 7. DISPLAY STATUS */
					+ "<td class=\"text-center\">"
					+ displayStatusDisplay
					+ "</td>"


					/* 8. ORDER NUMBER */
					+ "<td class=\"text-center\">"
					+ ITEHS_safeText(item.orderNo)
					+ "</td>"


					/* 9. ACTIONS -> EDIT + DELETE */
					+ "<td class=\"text-center\">"

					+ "<div class=\"itehs-app-row-actions\">"

					+ editButton

					+ " "

					+ deleteButton

					+ "</div>"

					+ "</td>"


					+ "</tr>";
			}
		);
	}
	else
	{
		html =
			"<tr>"
			+ "<td class=\"nrec\" colspan=\"9\">"
			+ "لا توجد سجلات (No Records Found)"
			+ "</td>"
			+ "</tr>";
	}


	$("#itehs-app-tbody").html(
		html
	);
}
// ###########################################################################################################################################


// ###########################################################################################################################################
/* APP SETUP -> PAGINATION */

function ITEHS_buildAppSetupPagination(totalPages, currentPage) {
	var $pager = $("#itehs-app-pagination");

	$pager.empty();

	if (totalPages <= 1) {
		return;
	}

	var html = "";
	var i;

	html +=
		"<button type='button' " +
		"class='btn btn-xs btn-default' " +
		"onclick='ITEHS_goToAppSetupPage(" + (currentPage - 1) + ")' " +
		(currentPage === 0 ? "disabled" : "") +
		">" +
		"السابق (Previous)" +
		"</button> ";

	for (i = 0; i < totalPages; i++) {
		html +=
			"<button type='button' " +
			"class='btn btn-xs " +
			(i === currentPage ? "btn-success" : "btn-default") +
			"' " +
			"onclick='ITEHS_goToAppSetupPage(" + i + ")'>" +
			(i + 1) +
			"</button> ";
	}

	html +=
		"<button type='button' " +
		"class='btn btn-xs btn-default' " +
		"onclick='ITEHS_goToAppSetupPage(" + (currentPage + 1) + ")' " +
		(currentPage === totalPages - 1 ? "disabled" : "") +
		">" +
		"التالي (Next)" +
		"</button>";

	$pager.html(html);
}


function ITEHS_goToAppSetupPage(pageNo) {
	if (pageNo < 0) {
		return;
	}

	ITEHS_loadAppSetupTable(pageNo);
}

// ###########################################################################################################################################


// ###########################################################################################################################################
/* APP SETUP -> PAGE INFORMATION */

function ITEHS_buildAppSetupPageInfo(response) {
	if (!response || response.totalElements === 0) {
		$("#itehs-app-page-info").html(
			"0 Records"
		);

		return;
	}

	var start =
		(response.number * response.size) + 1;

	var end =
		start + response.numberOfElements - 1;

	$("#itehs-app-page-info").html(
		"Showing "
		+ start
		+ " - "
		+ end
		+ " of "
		+ response.totalElements
		+ " Records"
	);
}

// ###########################################################################################################################################


// ###########################################################################################################################################
/* APP SETUP -> SEARCH */

$(document).on("keyup", "#itehs-app-search", function() {
	ITEHS_appCurrentSearch = $(this).val();

	ITEHS_loadAppSetupTable(0);
});

// ###########################################################################################################################################


// ###########################################################################################################################################
/* APP SETUP -> STATUS FILTER */

$(document).on("change", "#itehs-app-filter-status", function() {
	ITEHS_appCurrentStatus = $(this).val();

	ITEHS_loadAppSetupTable(0);
});

// ###########################################################################################################################################


// ###########################################################################################################################################
/* APP SETUP -> PAGE SIZE */

$(document).on("change", "#itehs-app-page-size", function() {
	var selectedSize =
		parseInt($(this).val(), 10);

	if (isNaN(selectedSize) || selectedSize <= 0) {
		selectedSize = 10;
	}

	ITEHS_appPageSize = selectedSize;

	ITEHS_loadAppSetupTable(0);
});

// ###########################################################################################################################################


// ###########################################################################################################################################
/* APP SETUP -> EDIT / DETAILS */

function ITEHS_editAppSetup(appId) {
	console.log(
		"Loading Application for edit : "
		+ appId
	);

	$.ajax(
		{
			url:
				IE11_contextPath
				+ "itehs_app_setup_rest/details/"
				+ appId,

			type: "GET",

			dataType: "json",

			success: function(app) {
				$("#itehs-app-id").val(app.appId);

				$("#itehs-app-name").val(app.appName);
				$("#itehs-app-code").val(app.appCode);
				$("#itehs-app-title-en").val(app.appTitleEn);
				$("#itehs-app-title-ar").val(app.appTitleAr);
				$("#itehs-app-description").val(app.appDescription);
				$("#itehs-app-color-code").val(app.colorCode);
				$("#itehs-app-emoji-code").val(app.emojiCode);
				$("#itehs-app-order-no").val(app.orderNo);
				$("#itehs-app-status").val(app.status);
				$("#itehs-app-display-status").val(app.displayStatus);

				ITEHS_updateAppColorPreview();
				ITEHS_updateAppEmojiPreview();

				$("#itehs-app-form-title").html(
					"&#9998; تعديل التطبيق (Edit Application)"
				);

				$("#itehs-app-save-btn").html(
					"&#10004; تحديث التطبيق (Update Application)"
				);

				$("#itehs-app-cancel-btn").show();

				$("#itehs-app-name").focus();
			},

			error: function(xhr) {
				console.log(xhr);

				ITEHS_handleAppSetupError(
					xhr,
					"Unable to load Application."
				);
			}
		});
}

// ###########################################################################################################################################


// ###########################################################################################################################################
/* APP SETUP -> HARD DELETE */
// LEGACY -> DO NOT REMOVE

function ITEHS_deleteAppSetup(appId) {
	if (!confirm("Are you sure you want to permanently delete this Application?")) {
		return;
	}

	$.ajax(
		{
			url:
				IE11_contextPath
				+ "itehs_app_setup_rest/delete/"
				+ appId,

			type: "DELETE",

			success: function(response) {
				alert(response);

				ITEHS_loadAppSetupTable(
					ITEHS_appCurrentPage
				);
			},

			error: function(xhr) {
				ITEHS_handleAppSetupError(
					xhr,
					"Unable to delete Application."
				);
			}
		});
}

// ###########################################################################################################################################


// ###########################################################################################################################################
/* APP SETUP -> SOFT DELETE */

function ITEHS_deleteAppSetup_SOFT(appId) {
	if (!confirm("Are you sure you want to delete this Application?")) {
		return;
	}

	if (
		IE11_sso_logged_mid === null
		|| IE11_sso_logged_mid === undefined
		|| IE11_sso_logged_mid === ""
	) {
		alert(
			"Unable to identify the logged-in user."
		);

		return;
	}

	$.ajax(
		{
			url:
				IE11_contextPath
				+ "itehs_app_setup_rest/delete_soft/"
				+ appId
				+ "?deletedBy="
				+ encodeURIComponent(
					IE11_sso_logged_mid
				),

			type: "DELETE",

			success: function(response) {
				alert(response);

				/*
				 * If the deleted record was the record
				 * currently being edited, reset the form.
				 */
				if (
					String($("#itehs-app-id").val())
					=== String(appId)
				) {
					ITEHS_clearAppSetupForm();
				}

				ITEHS_loadAppSetupTable(
					ITEHS_appCurrentPage
				);
			},

			error: function(xhr) {
				console.log("======================================");
				console.log("APP SETUP -> SOFT DELETE ERROR");
				console.log("Status : ", xhr.status);
				console.log("Response : ", xhr.responseText);
				console.log("======================================");

				ITEHS_handleAppSetupError(
					xhr,
					"Unable to delete Application."
				);
			}
		});
}

// ###########################################################################################################################################


// ###########################################################################################################################################
/* APP SETUP -> ERROR HANDLER */

function ITEHS_handleAppSetupError(xhr, defaultMessage) {
	var errorMessage = defaultMessage;

	if (xhr && xhr.responseText) {
		try {
			var errorResponse =
				JSON.parse(xhr.responseText);

			if ($.isArray(errorResponse)) {
				if (
					errorResponse.length > 0
					&& errorResponse[0].defaultMessage
				) {
					errorMessage =
						errorResponse[0].defaultMessage;
				}
			}
			else if (errorResponse.message) {
				errorMessage =
					errorResponse.message;
			}
			else {
				errorMessage =
					xhr.responseText;
			}
		}
		catch (e) {
			errorMessage =
				xhr.responseText;
		}
	}

	alert(errorMessage);
}

// ###########################################################################################################################################


// ###########################################################################################################################################
/* APP SETUP -> SAFE TABLE TEXT */

function ITEHS_safeText(value) {
	if (
		value === null
		|| value === undefined
	) {
		return "";
	}

	return $("<div>")
		.text(value)
		.html();
}

// ###########################################################################################################################################


// ###########################################################################################################################################
/* APP SETUP -> COLOR PREVIEW */

function ITEHS_updateAppColorPreview() {
	var colorCode =
		$.trim(
			$("#itehs-app-color-code").val()
		);

	if (colorCode === "") {
		colorCode = "#ffffff";
	}

	$("#itehs-app-color-preview")
		.css(
			"background-color",
			colorCode
		);
}


$(document).on(
	"keyup change",
	"#itehs-app-color-code",
	function() {
		ITEHS_updateAppColorPreview();
	}
);

// ###########################################################################################################################################


// ###########################################################################################################################################
/* APP SETUP -> EMOJI PREVIEW */

function ITEHS_updateAppEmojiPreview() {
	var emojiCode =
		$.trim(
			$("#itehs-app-emoji-code").val()
		);

	if (emojiCode === "") {
		$("#itehs-app-emoji-preview")
			.html("&#128187;");

		return;
	}

	$("#itehs-app-emoji-preview")
		.html(emojiCode);
}


$(document).on(
	"keyup change",
	"#itehs-app-emoji-code",
	function() {
		ITEHS_updateAppEmojiPreview();
	}
);

// ###########################################################################################################################################


// ###########################################################################################################################################
/* COMPATIBILITY WITH EXISTING TAB NAVIGATION */

/*
 * Your existing ITEHS_goTab("apps") calls filterApps().
 * Keep this compatibility function instead of modifying
 * the tab architecture right now.
 */
function filterApps() {
	ITEHS_loadAppSetupTable(0);
}

// ###########################################################################################################################################
```

### Actual markup: ITEHS_app_form.html

```html
<html xmlns:th="http://www.thymeleaf.org">

<!--  ########################################################################################################################################## -->
<div th:fragment="ITEHS_app_form">

	<div class="ptitle">
		&#128187; التطبيقات
		<small>Applications — إدارة التطبيقات</small>
	</div>

	<!-- <div class="fsec"> -->
	<div class="fsec itehs-app-form">
		<h4 id="itehs-app-form-title">
			&#10133; إضافة تطبيق (Add Application)
		</h4>

		<input type="hidden" id="itehs-app-id">


		<!-- ======================================================================================================= -->
		<!-- ROW 1 : 4 ATTRIBUTES -->
		<!-- ======================================================================================================= -->
		<div class="fr">

			<div class="fc">
				<label>اسم التطبيق (Application / WAR Name)</label>
				<input type="text" id="itehs-app-name" maxlength="100" placeholder="Example: PATMRD">
			</div>

			<div class="fc">
				<label>رمز التطبيق (Application Code)</label>
				<input type="text" id="itehs-app-code" maxlength="50" placeholder="Example: APP_PATMRD">
			</div>

			<div class="fc">
				<label>الاسم الإنجليزي (English Title)</label>
				<input type="text" id="itehs-app-title-en" maxlength="200" placeholder="Enter English title">
			</div>

			<div class="fc">
				<label>الاسم العربي (Arabic Title)</label>
				<input type="text" id="itehs-app-title-ar" maxlength="200" dir="rtl" placeholder="أدخل الاسم العربي">
			</div>

		</div>


		<!-- ======================================================================================================= -->
		<!-- ROW 3 : 4 ATTRIBUTES -->
		<!-- ======================================================================================================= -->
		<div class="fr">

			<div class="fc">

				<label>رمز اللون (Color Code)</label>

				<div style="display:table;width:100%;">

					<div style="display:table-cell;vertical-align:middle;">
						<input type="text" id="itehs-app-color-code" maxlength="20" placeholder="#1A7A4A">
					</div>

					<!--
					<div style="display:table-cell;width:42px;vertical-align:middle;padding-left:8px;">

						<span id="itehs-app-color-preview"
							  title="Color Preview"
							  style="display:block;width:34px;height:34px;border:1px solid #ccc;border-radius:5px;background:#ffffff;">
						</span>

					</div>
					-->

				</div>

			</div>


			<div class="fc">

				<label>رمز الإيموجي (Emoji Code)</label>

				<div style="display:table;width:100%;">

					<div style="display:table-cell;vertical-align:middle;">
						<input type="text" id="itehs-app-emoji-code" maxlength="50" placeholder="Example: &#128187;">
					</div>

					<!--
					<div style="display:table-cell;width:42px;vertical-align:middle;padding-left:8px;">

						<span id="itehs-app-emoji-preview"
							  style="display:block;text-align:center;font-size:24px;line-height:34px;">
							&#128187;
						</span>

					</div>
					-->

				</div>

			</div>


			<div class="fc">
				<label>ترتيب العرض (Display Order)</label>

				<input type="number" id="itehs-app-order-no" min="1" step="1" placeholder="Example: 1">
			</div>


			<div class="fc">
				<label>الحالة (Status)</label>

				<select id="itehs-app-status">
					<option value="Y">نشط (Active)</option>
					<option value="N">غير نشط (Inactive)</option>
				</select>
			</div>

		</div>


		<!-- ======================================================================================================= -->
		<!-- ROW 4 : DISPLAY STATUS + DESCRIPTION -->
		<!-- ======================================================================================================= -->
		<div class="fr">

			<div class="fc itehs-app-display-status-field">

				<label>حالة العرض (Display Status)</label>

				<select id="itehs-app-display-status">
					<option value="Y">عرض (Visible)</option>
					<option value="N">إخفاء (Hidden)</option>
				</select>

			</div>

			<div class="fc itehs-app-description-field">

				<label>الوصف (Description)</label>

				<textarea id="itehs-app-description" rows="3" maxlength="1000"
					placeholder="Enter application description"></textarea>

			</div>

		</div>


		<!-- ======================================================================================================= -->
		<!-- FORM ACTIONS -->
		<!-- ======================================================================================================= -->
		<div style="margin-top:12px;">

			<button type="button" id="itehs-app-save-btn" class="btn-sv itehs-app-action-btn" style="margin-top:8px;"
				onclick="ITEHS_saveAppSetup()">

				&#10004; حفظ التطبيق (Save Application)

			</button>

			<button type="button" id="itehs-app-cancel-btn" class="btn btn-default itehs-app-action-btn"
				style="display:none;margin-top:8px;" onclick="ITEHS_cancelAppEdit()">

				&#10006; إلغاء التعديل (Cancel Edit)

			</button>

		</div>

	</div>

</div>
<!--  ########################################################################################################################################## -->

</html>
```

### Actual markup: ITEHS_app_table.html

```html
<html xmlns:th="http://www.thymeleaf.org">

<!--  ########################################################################################################################################## -->
<div th:fragment="ITEHS_app_table">
	
	    <div style="margin-bottom:10px;">

        <div class="row">

            <div class="col-sm-6">
                <input type="text"
                       id="itehs-app-search"
                       class="form-control"
                       placeholder="بحث داخل التطبيقات (Search Applications)">
            </div>

            <div class="col-sm-3">
                <select id="itehs-app-filter-status"
                        class="form-control">
                    <option value="">جميع الحالات (All Statuses)</option>
                    <option value="Y">نشط (Active)</option>
                    <option value="N">غير نشط (Inactive)</option>
                </select>
            </div>

            <div class="col-sm-3">
                <select id="itehs-app-page-size"
                        class="form-control">
                    <option value="5">5 Records</option>
                    <option value="10" selected>10 Records</option>
                    <option value="25">25 Records</option>
                    <option value="50">50 Records</option>
                </select>
            </div>

        </div>

    </div>

    <div class="table-responsive">

        <table class="rt" id="itehs-app-table">

            <thead>
                <tr>
                    <th>#</th>
                    <th>التطبيق (Application)</th>
                    <th>الرمز (Code)</th>
                    <th>الاسم الإنجليزي (English Title)</th>
                    <th>الاسم العربي (Arabic Title)</th>
                    <th>الحالة (Status)</th>
                    <th>العرض (Display)</th>
                    <th>الترتيب (Order)</th>
                    <th>إجراءات (Actions)</th>
                </tr>
            </thead>

            <tbody id="itehs-app-tbody">
                <tr>
                    <td class="nrec" colspan="9">
                        جاري تحميل التطبيقات... (Loading Applications...)
                    </td>
                </tr>
            </tbody>

        </table>

    </div>

    <div class="row" style="margin-top:15px;">

        <div class="col-sm-4">
            <div id="itehs-app-page-info"
                 style="font-size:12px;padding-top:5px;">
            </div>
        </div>

        <div class="col-sm-8 text-right">
            <div id="itehs-app-pagination"></div>
        </div>

    </div>
	
</div>
<!--  ########################################################################################################################################## -->

</html>
```

### Actual markup: ITEHS_app_tab.html

```html
<html xmlns:th="http://www.thymeleaf.org">

<!--  ########################################################################################################################################## -->
<div th:fragment="ITEHS_app_tab">

	<div th:replace="itehs/appSetup/ITEHS_app_form :: ITEHS_app_form"></div>
	<div th:replace="itehs/appSetup/ITEHS_app_table :: ITEHS_app_table"></div>
	
	
</div>
<!--  ########################################################################################################################################## -->

</html>
```

## 7. Loader and tab orchestration
Check that the target element exists before invoking a page initializer. Preserve the existing ITEHS namespace and tab activation logic. Do not request all data for unrelated tabs unless required.

### itehs_loaders.js

```javascript
// ###########################################################################################################################################
							// LOAD FUNCTION
function ITEHS_CommonControls()
{
	console.log("Hello from -> ITEHS_CommonControls");
    IE11_loadDatePickers();
    IE11_loadTimeDropdown();
    IE11_setCurrentTime();
   // BDS_loadStatusDropdown();
   // BDS_loadBloodDropdown();
  //  BDS_loadAssistantStaffDropdown();
   // BDS_loadDonationStatusDropdown();
   // BDS_loadCampaignStatusDropdown();
    IE11_loadUnitSearch("#bds_dash_unit", "#bds_dash_unit_code", "#bds_dash_unit_results");
}


// ###########################################################################################################################################
										/* ITEHS SIDEBAR */

function ITEHS_Sidebar()
{

}

// ###########################################################################################################################################


// ###########################################################################################################################################
										/* APP SETUP */

function ITEHS_AppSetup()
{
    console.log("Function -> ITEHS_AppSetup");

    var appTableBodyExists = $("#itehs-app-tbody").length > 0;
    var appSetupFunctionExists = typeof ITEHS_AppSetupPage === "function";

    console.log("ITEHS App tbody exists -> " + appTableBodyExists);
    console.log("ITEHS_AppSetupPage function exists -> " + appSetupFunctionExists);

    if(appTableBodyExists && appSetupFunctionExists)
    {
        console.log("Calling -> ITEHS_AppSetupPage");
        ITEHS_AppSetupPage();
    }
    else
    {
        console.log("ITEHS_AppSetupPage NOT called.");
    }
}

// ###########################################################################################################################################



// ###########################################################################################################################################
										/* ITEHS APPLICATION */

function ITEHS_ITEHSApplication()
{
    console.log("Initializing KNG ITEHS Application...");

    ITEHS_CommonControls();
  //  ITEHS_Sidebar();
    ITEHS_AppSetup();
    console.log( "KNG ITEHS Application Initialization Completed.");
}

// ###########################################################################################################################################


// Main object to load all the necessary functions.
$(document).ready(function()
{
	ITEHS_ITEHSApplication();
});

// ###########################################################################################################################################
```

### itehs_as.js

```javascript
// --------------------------------------------------------------------------------------------------------------------
// IETHS COMMON HELPER METHODS
// --------------------------------------------------------------------------------------------------------------------

function ITEHS_el(id)
{
    return document.getElementById(id);
}


// --------------------------------------------------------------------------------------------------------------------
// ITEHS TAB NAVIGATION
// --------------------------------------------------------------------------------------------------------------------

function ITEHS_goTab(id)
{
    var panes = ['apps', 'modules', 'users', 'privileges', 'reports', 'templates', 'offices'], i;

    for (i = 0; i < panes.length; i++)
    {
        var p = ITEHS_el('tp-' + panes[i]);
        var b = ITEHS_el('tbn-' + panes[i]);

        if (panes[i] === id)
        {
            if (p) p.className = 'tpane on';
            if (b) b.className = 'tbtn on';
        }
        else
        {
            if (p) p.className = 'tpane';
            if (b) b.className = 'tbtn';
        }
    }

    switch (id)
    {
        case "apps":
            filterApps();
            break;

        case "modules":
            filterModules();
            break;

        case "users":
            filterUsers();
            break;

        case "privileges":
            filterPrivileges();
            break;

        case "reports":
            filterReports();
            break;

        case "templates":
            filterTemplates();
            break;
            
        case "offices":
            filterOffices();
            break;    
            
    }
}


// --------------------------------------------------------------------------------------------------------------------
// INITIALIZE ACTIVE TAB
// --------------------------------------------------------------------------------------------------------------------

function ITEHS_initialiseActiveTab()
{
    console.log("Initializing active ITEHS tab.");

    var activeTab = $(".tbtn.on");

    if (activeTab.length > 0)
    {
        activeTab.trigger("click");
    }
}
```

## 8. Module-specific JavaScript contracts
The following source-derived function, endpoint and DOM inventory covers each requested tab script. Use the matching full local source before generating code. Child forms must load parent options and send the correct parent IDs; reset dependent selections when the parent changes. Association forms must preserve both foreign keys. Never assume every module uses the same route or DTO shape.

### itehs_as_tab_us.js
Functions: ITEHS_initUserSetup, ITEHS_saveUserSetup, ITEHS_validateUserSetupForm, ITEHS_isValidUserSetupLong, ITEHS_createUserSetup, ITEHS_updateUserSetup, ITEHS_clearUserSetupForm, ITEHS_cancelUserSetupEdit, ITEHS_loadUserSetupTable, ITEHS_buildUserSetupTable, ITEHS_editUserSetup, ITEHS_formatUserSetupDate, ITEHS_deleteUserSetup_SOFT, ITEHS_buildUserSetupPagination, ITEHS_goToUserSetupPage, ITEHS_buildUserSetupPageInfo, ITEHS_userSetupSafeText, ITEHS_handleUserSetupError.

Endpoint literals and HTTP methods (in source order):

```javascript
+ "itehs_user_setup_rest/create",
type:
+ "itehs_user_setup_rest/update/"
type:
+ "itehs_user_setup_rest/page"
type:
+ "itehs_user_setup_rest/details/"
type:
+ "itehs_user_setup_rest/delete_soft/"
type:
```
DOM IDs: #10004, #10133, #itehs-user-setup-cancel-btn, #itehs-user-setup-civil-id, #itehs-user-setup-dob, #itehs-user-setup-filter-status, #itehs-user-setup-form-title, #itehs-user-setup-gender, #itehs-user-setup-id, #itehs-user-setup-label, #itehs-user-setup-military-id, #itehs-user-setup-name-ar, #itehs-user-setup-name-en, #itehs-user-setup-page-info, #itehs-user-setup-page-size, #itehs-user-setup-pagination, #itehs-user-setup-password, #itehs-user-setup-rank, #itehs-user-setup-save-btn, #itehs-user-setup-search, #itehs-user-setup-status, #itehs-user-setup-sysuid, #itehs-user-setup-tbody, #itehs-user-setup-unit, #itehs-user-setup-unit-code

### itehs_as_tab_ms.js
Functions: ITEHS_ModuleSetupPage, ITEHS_saveModuleSetup, ITEHS_validateModuleSetupForm, ITEHS_createModuleSetup, ITEHS_updateModuleSetup, ITEHS_clearModuleSetupForm, ITEHS_cancelModuleEdit, ITEHS_loadModuleSetupTable, ITEHS_buildModuleSetupTable, ITEHS_buildModuleSetupPagination, ITEHS_goToModuleSetupPage, ITEHS_buildModuleSetupPageInfo, ITEHS_editModuleSetup, ITEHS_deleteModuleSetup, ITEHS_deleteModuleSetup_SOFT, ITEHS_handleModuleSetupError, filterModules.

Endpoint literals and HTTP methods (in source order):

```javascript
+ "itehs_module_setup_rest/create",
type:
+ "itehs_module_setup_rest/update/"
type:
+ "itehs_module_setup_rest/page"
type:
+ "itehs_module_setup_rest/details/"
type:
+ "itehs_module_setup_rest/delete/"
type:
+ "itehs_module_setup_rest/delete_soft/"
type:
```
DOM IDs: #10004, #itehs-module-cancel-btn, #itehs-module-code, #itehs-module-display-status, #itehs-module-emoji-code, #itehs-module-filter-status, #itehs-module-font-icon, #itehs-module-form-title, #itehs-module-id, #itehs-module-name-ar, #itehs-module-name-en, #itehs-module-order-no, #itehs-module-page-info, #itehs-module-page-size, #itehs-module-pagination, #itehs-module-save-btn, #itehs-module-search, #itehs-module-status, #itehs-module-sub-module-status, #itehs-module-tbody, #itehs-module-url-link

### itehs_as_tab_ps.js
Functions: ITEHS_initPrivilegeSetup, ITEHS_savePrivilegeSetup, ITEHS_validatePrivilegeSetupForm, ITEHS_createPrivilegeSetup, ITEHS_updatePrivilegeSetup, ITEHS_clearPrivilegeSetupForm, ITEHS_cancelPrivilegeSetupEdit, ITEHS_loadPrivilegeSetupTable, ITEHS_buildPrivilegeSetupTable, ITEHS_editPrivilegeSetup, ITEHS_deletePrivilegeSetup_SOFT, ITEHS_buildPrivilegeSetupPagination, ITEHS_goToPrivilegeSetupPage, ITEHS_buildPrivilegeSetupPageInfo, ITEHS_privilegeSetupSafeText, ITEHS_handlePrivilegeSetupError, filterPrivileges.

Endpoint literals and HTTP methods (in source order):

```javascript
+ "itehs_priv_setup_rest/create",
type:
+ "itehs_priv_setup_rest/update/"
type:
+ "itehs_priv_setup_rest/page"
type:
+ "itehs_priv_setup_rest/details/"
type:
+ "itehs_priv_setup_rest/delete_soft/"
type:
```
DOM IDs: #10004, #10133, #itehs-priv-setup-cancel-btn, #itehs-priv-setup-code, #itehs-priv-setup-display-status, #itehs-priv-setup-filter-status, #itehs-priv-setup-form-title, #itehs-priv-setup-id, #itehs-priv-setup-name-ar, #itehs-priv-setup-name-en, #itehs-priv-setup-order-no, #itehs-priv-setup-page-info, #itehs-priv-setup-page-size, #itehs-priv-setup-pagination, #itehs-priv-setup-save-btn, #itehs-priv-setup-search, #itehs-priv-setup-status, #itehs-priv-setup-tbody

### itehs_as_tab_rs.js
Functions: ITEHS_initReportSetup, ITEHS_saveReportSetup, ITEHS_validateReportSetupForm, ITEHS_createReportSetup, ITEHS_updateReportSetup, ITEHS_clearReportSetupForm, ITEHS_cancelReportSetupEdit, ITEHS_loadReportSetupTable, ITEHS_buildReportSetupTable, ITEHS_editReportSetup, ITEHS_deleteReportSetup_SOFT, ITEHS_buildReportSetupPagination, ITEHS_goToReportSetupPage, ITEHS_buildReportSetupPageInfo, ITEHS_reportSafeText, ITEHS_handleReportSetupError, filterReports.

Endpoint literals and HTTP methods (in source order):

```javascript
+ "itehs_report_setup_rest/create",
type:
+ "itehs_report_setup_rest/update/"
type:
+ "itehs_report_setup_rest/page"
type:
+ "itehs_report_setup_rest/details/"
type:
+ "itehs_report_setup_rest/delete_soft/"
type:
```
DOM IDs: #10004, #10133, #itehs-report-cancel-btn, #itehs-report-display-status, #itehs-report-filter-status, #itehs-report-form-title, #itehs-report-id, #itehs-report-name-ar, #itehs-report-name-en, #itehs-report-order-no, #itehs-report-page-info, #itehs-report-page-size, #itehs-report-pagination, #itehs-report-save-btn, #itehs-report-search, #itehs-report-status, #itehs-report-sub-report-status, #itehs-report-tbody

### itehs_as_tab_sub_rs.js
Functions: ITEHS_initSubReportSetup, ITEHS_loadSubReportParentReports, ITEHS_saveSubReportSetup, ITEHS_validateSubReportSetupForm, ITEHS_createSubReportSetup, ITEHS_updateSubReportSetup, ITEHS_clearSubReportSetupForm, ITEHS_cancelSubReportSetupEdit, ITEHS_loadSubReportSetupTable, ITEHS_buildSubReportSetupTable, ITEHS_getSubReportParentReportDisplay, ITEHS_editSubReportSetup, ITEHS_deleteSubReportSetup_SOFT, ITEHS_buildSubReportSetupPagination, ITEHS_goToSubReportSetupPage, ITEHS_buildSubReportSetupPageInfo, ITEHS_subReportSafeText, ITEHS_handleSubReportSetupError, filterSubReports.

Endpoint literals and HTTP methods (in source order):

```javascript
+ "itehs_report_setup_rest/all",
type:
+ "itehs_sub_report_setup_rest/create",
type:
+ "itehs_sub_report_setup_rest/update/"
type:
+ "itehs_sub_report_setup_rest/page"
type:
+ "itehs_sub_report_setup_rest/details/"
type:
+ "itehs_sub_report_setup_rest/delete_soft/"
type:
```
DOM IDs: #10004, #10133, #itehs-sub-report-button-class, #itehs-sub-report-cancel-btn, #itehs-sub-report-display-status, #itehs-sub-report-filter-status, #itehs-sub-report-form-title, #itehs-sub-report-id, #itehs-sub-report-modal-target, #itehs-sub-report-name-ar, #itehs-sub-report-name-en, #itehs-sub-report-order-no, #itehs-sub-report-page-info, #itehs-sub-report-page-size, #itehs-sub-report-pagination, #itehs-sub-report-report-id, #itehs-sub-report-save-btn, #itehs-sub-report-search, #itehs-sub-report-status, #itehs-sub-report-tbody

### itehs_as_tab_sub_ms.js
Functions: ITEHS_initSubModuleSetup, ITEHS_loadSubModuleParentModules, ITEHS_saveSubModuleSetup, ITEHS_validateSubModuleSetupForm, ITEHS_createSubModuleSetup, ITEHS_updateSubModuleSetup, ITEHS_clearSubModuleSetupForm, ITEHS_cancelSubModuleEdit, ITEHS_loadSubModuleSetupTable, ITEHS_buildSubModuleSetupTable, ITEHS_getSubModuleParentModuleDisplay, ITEHS_editSubModuleSetup, ITEHS_deleteSubModuleSetup_SOFT, ITEHS_buildSubModuleSetupPagination, ITEHS_goToSubModuleSetupPage, ITEHS_buildSubModuleSetupPageInfo, ITEHS_subModuleSafeText, ITEHS_handleSubModuleSetupError, filterSubModules.

Endpoint literals and HTTP methods (in source order):

```javascript
+ "itehs_module_setup_rest/active",
type:
+ "itehs_sub_module_setup_rest/create",
type:
+ "itehs_sub_module_setup_rest/update/"
type:
+ "itehs_sub_module_setup_rest/page"
type:
+ "itehs_sub_module_setup_rest/details/"
type:
+ "itehs_sub_module_setup_rest/delete_soft/"
type:
```
DOM IDs: #10004, #10133, #itehs-sub-module-cancel-btn, #itehs-sub-module-code, #itehs-sub-module-display-status, #itehs-sub-module-emoji-code, #itehs-sub-module-filter-status, #itehs-sub-module-font-icon, #itehs-sub-module-form-title, #itehs-sub-module-id, #itehs-sub-module-module-id, #itehs-sub-module-name-ar, #itehs-sub-module-name-en, #itehs-sub-module-order-no, #itehs-sub-module-page-info, #itehs-sub-module-page-size, #itehs-sub-module-pagination, #itehs-sub-module-save-btn, #itehs-sub-module-search, #itehs-sub-module-status, #itehs-sub-module-sub-option-status, #itehs-sub-module-tbody, #itehs-sub-module-url-link

### itehs_as_tab_sub_opt.js
Functions: ITEHS_initSubOptionSetup, ITEHS_loadSubOptionParentModules, ITEHS_loadSubOptionParentSubModules, ITEHS_subOptionParentTypeChanged, ITEHS_saveSubOptionSetup, ITEHS_validateSubOptionSetupForm, ITEHS_createSubOptionSetup, ITEHS_updateSubOptionSetup, ITEHS_clearSubOptionSetupForm, ITEHS_cancelSubOptionEdit, ITEHS_loadSubOptionSetupTable, ITEHS_buildSubOptionSetupTable, ITEHS_getSubOptionParentDisplay, ITEHS_editSubOptionSetup, ITEHS_deleteSubOptionSetup_SOFT, ITEHS_buildSubOptionSetupPagination, ITEHS_goToSubOptionSetupPage, ITEHS_buildSubOptionSetupPageInfo, ITEHS_subOptionSafeText, ITEHS_handleSubOptionSetupError.

Endpoint literals and HTTP methods (in source order):

```javascript
+ "itehs_module_setup_rest/active",
type:
+ "itehs_sub_module_setup_rest/active",
type:
+ "itehs_sub_option_setup_rest/create",
type:
+ "itehs_sub_option_setup_rest/update/"
type:
+ "itehs_sub_option_setup_rest/page"
type:
+ "itehs_sub_option_setup_rest/details/"
type:
+ "itehs_sub_option_setup_rest/delete_soft/"
type:
```
DOM IDs: #10004, #10133, #itehs-sub-option-cancel-btn, #itehs-sub-option-code, #itehs-sub-option-description, #itehs-sub-option-display-status, #itehs-sub-option-filter-status, #itehs-sub-option-font-icon, #itehs-sub-option-form-title, #itehs-sub-option-id, #itehs-sub-option-label, #itehs-sub-option-module-id, #itehs-sub-option-name-ar, #itehs-sub-option-name-en, #itehs-sub-option-order-no, #itehs-sub-option-page-info, #itehs-sub-option-page-size, #itehs-sub-option-pagination, #itehs-sub-option-parent-type, #itehs-sub-option-save-btn, #itehs-sub-option-search, #itehs-sub-option-status, #itehs-sub-option-sub-module-id, #itehs-sub-option-tbody, #itehs-sub-option-type, #itehs-sub-option-url-link

### itehs_as_tab_ts.js
Functions: ITEHS_initTemplateSetup, ITEHS_saveTemplateSetup, ITEHS_validateTemplateSetupForm, ITEHS_createTemplateSetup, ITEHS_updateTemplateSetup, ITEHS_clearTemplateSetupForm, ITEHS_cancelTemplateSetupEdit, ITEHS_loadTemplateSetupTable, ITEHS_buildTemplateSetupTable, ITEHS_editTemplateSetup, ITEHS_deleteTemplateSetup_SOFT, ITEHS_buildTemplateSetupPagination, ITEHS_goToTemplateSetupPage, ITEHS_buildTemplateSetupPageInfo, ITEHS_templateSafeText, ITEHS_handleTemplateSetupError, filterTemplates.

Endpoint literals and HTTP methods (in source order):

```javascript
+ "itehs_template_setup_rest/create",
type:
+ "itehs_template_setup_rest/update/"
type:
+ "itehs_template_setup_rest/page"
type:
+ "itehs_template_setup_rest/details/"
type:
+ "itehs_template_setup_rest/delete_soft/"
type:
```
DOM IDs: #10004, #10133, #itehs-template-cancel-btn, #itehs-template-code, #itehs-template-config-status, #itehs-template-display-status, #itehs-template-filter-status, #itehs-template-form-title, #itehs-template-id, #itehs-template-name-ar, #itehs-template-name-en, #itehs-template-order-no, #itehs-template-page-info, #itehs-template-page-size, #itehs-template-pagination, #itehs-template-save-btn, #itehs-template-search, #itehs-template-status, #itehs-template-tbody

### itehs_as_tab_tc.js
Functions: ITEHS_initTemplateConfigSetup, ITEHS_loadTemplateConfigTemplateDropdown, ITEHS_saveTemplateConfigSetup, ITEHS_validateTemplateConfigSetupForm, ITEHS_createTemplateConfigSetup, ITEHS_updateTemplateConfigSetup, ITEHS_clearTemplateConfigSetupForm, ITEHS_cancelTemplateConfigSetupEdit, ITEHS_loadTemplateConfigSetupTable, ITEHS_buildTemplateConfigSetupTable, ITEHS_getTemplateConfigTemplateDisplay, ITEHS_editTemplateConfigSetup, ITEHS_deleteTemplateConfigSetup_SOFT, ITEHS_buildTemplateConfigSetupPagination, ITEHS_goToTemplateConfigSetupPage, ITEHS_buildTemplateConfigSetupPageInfo, ITEHS_templateConfigSafeText, ITEHS_handleTemplateConfigSetupError.

Endpoint literals and HTTP methods (in source order):

```javascript
+ "itehs_template_setup_rest/active",
type:
+ "itehs_template_config_rest/create",
type:
+ "itehs_template_config_rest/update/"
type:
+ "itehs_template_config_rest/page"
type:
+ "itehs_template_config_rest/details/"
type:
+ "itehs_template_config_rest/delete_soft/"
type:
```
DOM IDs: #10004, #10133, #itehs-template-config-cancel-btn, #itehs-template-config-content-ar, #itehs-template-config-content-en, #itehs-template-config-display-status, #itehs-template-config-filter-status, #itehs-template-config-form-title, #itehs-template-config-id, #itehs-template-config-name-ar, #itehs-template-config-name-en, #itehs-template-config-order-no, #itehs-template-config-page-info, #itehs-template-config-page-size, #itehs-template-config-pagination, #itehs-template-config-save-btn, #itehs-template-config-search, #itehs-template-config-status, #itehs-template-config-tbody, #itehs-template-config-template-id

## 9. Agent generation checklist
1. Read entity/DTO/controller and verify endpoint contract, validation, ID types and response shape.
2. Select the matching master, child or mapping tab as reference. Create unique HTML IDs, form/table fragments and page state. Reuse existing styles and bilingual labels.
3. Implement initializer, form validation, DTO construction, create/update, edit/detail, cancel/reset, delete confirmation, table builder, search/status and pager. Bind events exactly once. Add loader and script registration only if missing.
4. Use local CSS from the reference folders after inspecting them. Check RTL alignment, font hierarchy, table overflow, button sizes and keyboard focus. Use existing Bootstrap 3 modal APIs and grid classes; do not invent new visual design without approval.
5. Verify loading, empty, failure and success states. Handle 400 validation, 401/403 authentication/authorization, 404 and server errors without clearing user input on failure. Disable duplicate submissions while requests are pending (recommended).
6. Test create/edit/delete, parent dropdowns, Arabic/English strings, search with special characters, page boundaries, filter reset, non-root WAR context, escaping and IE11. Verify exact DTO field names against backend; AppSetup mapper currently omits orderNo and displayStatus on update, which requires backend review.
7. Report files changed, tests performed and remaining blockers. Do not claim IE11 compatibility from syntax alone; test in the actual browser/environment.

## 10. Scope and limitations
This guide is based on static inspection of the uploaded archive. It includes actual reference excerpts and inventories, plus explicitly recommended safeguards. No browser, live REST server, database or Maven build was executed. The external MEDAS screenshot and primary/secondary CSS were unavailable; the coding agent must inspect them on the developer machine. Do not copy legacy defects or sensitive data blindly.
