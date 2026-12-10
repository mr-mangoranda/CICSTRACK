# OJT Coordinator Completion & Program Enhancements

Finish all remaining OJT Coordinator screens and remove the last placeholder actions in CICSTrack so Coordinators can manage partner Host Training Establishments (HTEs), customize student required hours, inspect real attendance and evaluation histories, generate live data-backed program reports, broadcast student announcements, and configure profile, notification, and semester settings—all backed by persistent local Room storage.

## User Review & Critical Decisions

> [!IMPORTANT]
> All product choices below were confirmed during clarification and govern this implementation. Review the scope and approve to begin building.

- **Confirmed Decision 1 — HTEs & Student Placements**: Coordinators can add and edit partner Host Training Establishments (name, address, default department) and customize required OJT hours per student directly within the placement workflow.
- **Confirmed Decision 2 — Program Reports & Export**: Program Reports compute real monthly and weekly totals directly from persisted attendance logs and intern evaluations (removing simulated month multipliers), with an in-app printable Program Report preview supporting both one-tap **Copy summary** and native Android **Share**.
- **Confirmed Decision 3 — Profile, Notifications & Semester Settings**: Coordinators can edit their display name and college/department, toggle persistent notification preferences, and update active semester/term and default required-hour program settings—eliminating all unfinished-screen placeholders.
- **Confirmed Decision 4 — Selected Enhancements**:
  1. Inline **Overview | Attendance | Evaluations** tabs on Student Details showing daily task logs and full supervisor evaluations.
  2. **Automatic student notifications** on placement assignments/updates plus a **Send Announcement** tool targeting all students, a specific program, or an individual student.
  3. **Live Activity Feed** modal accessible from the Coordinator Dashboard (plus a live current-date header replacing the static placeholder date).

---

## 1. Overview & Core Concept

- **What It Does**: Completes the OJT Coordinator portal in CICSTrack so every card, filter, report, and setting across all eight Coordinator screens operates on live, cross-role synchronized Room data shared seamlessly with Student and Site Supervisor flows.
- **Target Audience / Persona**: College OJT Coordinators managing CICS students (BSIT, BSCS, BSIS), Site Supervisors, and partner Host Training Establishments throughout a semester.
- **Key Value**: Gives Coordinators true end-to-end operational control—provisioning accounts, onboarding partner companies, placing students with tailored hour targets, broadcasting notices that land directly in students' inboxes, auditing real attendance logs and evaluations, and exporting accurate program summaries.

---

## 2. User Experience & Visual Design

### Key User Flows

1. **Coordinator Dashboard & Live Activity Feed**:
   - Opens with a live formatted date (`OJT COORDINATOR · <CURRENT DAY, DATE>`), dynamic greeting using the Coordinator's saved name, and the dark navy Program Overview card displaying the configurable active term label and live student, supervisor, establishment, and awaiting-placement counts.
   - A quick **Send announcement** action lets the Coordinator compose a title and message for *All Students*, *BSIT*, *BSCS*, *BSIS*, or a specific student, immediately persisting entries to each recipient's Student Notifications inbox and logging the broadcast.
   - Tapping the **Recent activity** card opens a scrollable **Live Activity Feed** modal displaying the latest 25 real program events with formatted timestamps; tapping any student-linked event jumps directly to that student's details screen.

2. **Partner HTE Management & Student Placement Flow**:
   - From **Manage Placements**, Coordinators can tap **Manage partner HTEs** to view all establishments (with assigned intern counts), add a new partner establishment (name, address, default department), or edit an existing establishment's details. Newly added HTEs appear immediately in both Placement and Create Supervisor dropdowns.
   - Selecting a student preloads their current placement and **Required OJT hours** (editable inline with validation, e.g., 480 or custom target). Saving the placement persists the assignment, updates the student's required hours, records an activity event, and automatically delivers a **Placement updated** notification to that student (routing directly to their Host Training Establishment screen).

3. **Student Monitoring & Rich Student Details (Inline Tabs)**:
   - On **Student Details**, a segmented pill control switches seamlessly between **Overview**, **Attendance**, and **Evaluations**:
     - **Overview**: Student identity, live progress bar (reflecting custom required hours), Host Training Establishment & supervisor card with **Update placement** link, latest attendance summary, and a **Send notice to student** quick action.
     - **Attendance**: Real chronological attendance log cards showing date, status pill (*Present*, *Pending*, *Returned*, *Checked In*, *Absent*), Time In / Out, credited duration, GPS verification indicator, student daily task/accomplishment log, and any supervisor review note.
     - **Evaluations**: Displays the Site Supervisor's live evaluation card (Draft or Submitted status, 1–5 star rating, Communication / Technical / Professionalism ratings, and written feedback) or a clear empty state when no evaluation has been started yet.

4. **Real Data-Backed Program Reports & Printable Export**:
   - Month filter dynamically lists available months derived from real attendance records plus the current month, paired with program scope filters (*All programs*, *BSIT*, *BSCS*, *BSIS*).
   - Monthly hours card, proportional **W1–W4 weekly bar chart** (with graceful zero-data empty state), attendance rate, average evaluation score, and evaluation completion ratio all compute directly from real Room attendance and evaluation rows.
   - Tapping **Export program report** opens an **in-app printable Program Report preview** displaying the term, period, program scope, summary metrics, weekly breakdown, and per-student progress table, with one-tap **Copy summary** (clipboard confirmation) and **Share report** (Android share sheet).

5. **Profile, Notifications & Semester Settings**:
   - Identity card includes an **Edit profile** action to update display name and college/department.
   - **Account info** displays complete Coordinator credentials; **Notifications** opens persistent preference toggles (*Account & placement updates*, *Pending evaluation alerts*, *Weekly program digest*) with a live `"X of 3 on ›"` indicator; **Privacy & security** opens the existing Change Password flow; **Language** displays `"English (PH)"` cleanly with no dead-end screen.
   - Tapping the **Program settings** card opens a **Configure Semester & Program** modal to edit the active academic term (e.g., `1st Semester 2026–2027`), default required OJT hours for new students, and program scope description—updating the Dashboard and Profile immediately.

### Visual Identity & Theme

- **Aesthetic Direction**: Clean institutional clarity—preserving CICSTrack's established Material 3 visual language across Student, Site Supervisor, and Coordinator flows so all three roles feel like one cohesive product.
- **Color Palette & Mood**: Soft cool-white canvas (`DashboardBg`), crisp white elevated cards (`PureWhite`, `20.dp` radius), deep navy hero summary cards (`DashboardProgressCardBg`) for program overview and monthly totals, vibrant cobalt accents (`OnboardingBrandBlue`) for primary CTAs and active segmented tabs, soft blue tints (`DashboardSoftBlueSurface`) for secondary surfaces and announcements, and semantic status tints (emerald for verified/present, amber for pending/draft, soft red for returned/destructive).
- **Typography & Hierarchy**: `InterFontFamily` across all headings (`24.sp` Bold), section/card titles (`14–18.sp` SemiBold/Bold), concise metadata labels (`10–12.sp`), and crisp tabular-feeling metrics (`27–30.sp` Bold) with `sp` scaling for accessibility.
- **Component Styling & Layout**: Edge-to-edge layout respecting `WindowInsets.statusBars` and `WindowInsets.navigationBars`, `widthIn(max = 342.dp)` centered column rhythm on mobile with clean `10–12.dp` spacing, and `48.dp` minimum touch targets on every button, tab, and modal row.

### Interactive Feedback & Motion

- Inline validation errors on HTE creation, required-hours editing, announcement composer, and settings modals prevent empty or duplicate submissions.
- Confirmation banners and button state transitions (e.g., `"Copied to clipboard"`, `"Announcement sent to X students"`, `"Placement updated"`) give immediate clarity without blocking workflow.
- Graceful empty states across Attendance history, Evaluations, Weekly chart, and Live Activity Feed ensure zero blank screens on fresh or filtered views.

---

## 3. Key Product Decisions & Trade-Offs

- **Decision 1 — Real Attendance Aggregation Over Simulated Ratios**:
  - *Chosen Approach*: Compute Coordinator Program Report monthly totals, W1–W4 weekly buckets, attendance rates, and evaluation metrics directly from persisted attendance and evaluation records.
  - *Why*: Eliminates discrepancies between what Students/Supervisors log and what the Coordinator sees in Program Reports, ensuring numbers update instantaneously after every attendance approval or evaluation submission.
  - *Alternatives Considered*: Keeping synthetic `monthFactor` scaling would look populated on arbitrary months but would contradict actual student logs.

- **Decision 2 — Single-Row Coordinator Settings Table vs. Separate Preferences Store**:
  - *Chosen Approach*: Store Coordinator profile department, notification preference toggles, and active academic term/default required hours in a lightweight Room table (`coordinator_settings`) migrated non-destructively from DB v5 to v6.
  - *Why*: Keeps 100% of app state reactive through existing Room `Flow` pipelines, preserves all seeded/user data via `MIGRATION_5_6`, and lets Dashboard, Reports, Create Account, and Profile stay reactively synchronized.
  - *Alternatives Considered*: Storing settings in DataStore/SharedPreferences would split reactive observation across two persistence layers.

- **Decision 3 — Unified Announcement & Placement Notification Pipeline**:
  - *Chosen Approach*: Reuse the existing persistent `student_notifications` table for both automatic placement alerts (targeting `HTE`) and Coordinator announcements (targeting `OJT_PROGRESS`).
  - *Why*: Every announcement or placement update created by a Coordinator immediately appears with unread status and deep-link navigation when the user switches to a Student account—creating a genuinely connected multi-role experience.

---

## 4. Technical Architecture & Data Strategy *(Technical Reference)*

### Architecture & Component Diagram

```text
┌─────────────────────────────────────────────────────────────────────────┐
│                    Local Room SQLite Database (v6)                      │
│  users │ student_profiles │ establishments │ placements │ activity_logs │
│  attendance_records │ intern_evaluations │ student_notifications        │
│  + coordinator_settings (new in MIGRATION_5_6)                          │
└──────────────────────────────────┬──────────────────────────────────────┘
                                   │ Reactive Flows & Atomic Transactions
                                   ▼
┌─────────────────────────────────────────────────────────────────────────┐
│                       CicstrackRepository                               │
│  • observeCoordinatorOverview() ──► combines users, profiles, HTEs,     │
│    placements, attendance, evaluations, recent activity & settings      │
│  • addOrUpdateEstablishment()  • assignPlacement(+requiredHours+notify) │
│  • sendCoordinatorAnnouncement()  • updateCoordinatorProfile/Settings() │
└──────────────────────────────────┬──────────────────────────────────────┘
                                   │ StateFlow<CoordinatorOverviewUiState>
                                   ▼
┌─────────────────────────────────────────────────────────────────────────┐
│                        CicstrackViewModel                               │
│  • Exposes reactive Coordinator state, user session & navigation stack  │
│  • Dispatches HTE CRUD, placement/hours saves, announcements & prefs    │
└──────────────────────────────────┬──────────────────────────────────────┘
                                   │ State & Callbacks
        ┌──────────────────────────┼──────────────────────────┐
        ▼                          ▼                          ▼
┌───────────────────┐    ┌─────────────────────┐    ┌────────────────────┐
│ Dashboard &       │    │ Placements &        │    │ Reports &          │
│ Activity Feed     │    │ Student Details     │    │ Profile Settings   │
│ • Live Date & Term│    │ • HTE Manager Modal │    │ • Real Monthly &   │
│ • Activity Modal  │    │ • Editable Hours    │    │   W1–W4 Analytics  │
│ • Broadcast Modal │    │ • Overview/Att/Eval │    │ • Printable Preview│
│                   │    │   Inline Tabs       │    │   + Copy & Share   │
│                   │    │ • Direct Notice CTA │    │ • Edit Profile,    │
│                   │    │                     │    │   Prefs & Semester │
└───────────────────┘    └─────────────────────┘    └────────────────────┘
```

### Data Model & State

- **Room Schema Upgrade (`v5 → v6` via `MIGRATION_5_6`)**:
  - Add `coordinator_settings` table (single-row config keyed by `user_id` or default `id = 1`) holding: `department`, `academic_term`, `program_scope`, `default_required_hours`, `notify_account_placement`, `notify_pending_evaluations`, `notify_weekly_digest`.
  - Add DAO methods to update establishments (`EstablishmentDao.update`), update student required hours (`StudentProfileDao.updateRequiredHours`), observe recent activity logs (`ActivityLogDao.observeRecent(limit = 25)`), and manage `coordinator_settings` (`CoordinatorSettingsDao`).
  - Seed default `coordinator_settings` idempotently on first launch or upgrade without touching existing user records.
- **Enriched Coordinator UI State**:
  - Extend `CoordinatorOverviewUiState` with `recentActivities`, `allAttendanceRecords`, `allEvaluations`, `coordinatorSettings` (term, scope, default required hours, department, notification prefs), plus pure helper methods for real monthly/weekly report analytics (`availableMonths`, `weeklyBucketsForMonthAndScope`, `loggedMinutesForMonthAndScope`, `attendanceRateForScope`, `evaluationMetricsForScope`, and per-student attendance/evaluation lookup).

### Interactive Component & State Mapping

- **Dashboard**:
  - Live formatted date & active semester label from `coordinatorSettings`.
  - **Recent activity** card → opens `CoordinatorActivityFeedDialog` (lists up to 25 `ActivityLogItem` rows; tapping a student-linked item navigates to `CoordinatorStudentDetails`).
  - **Send announcement** button → opens `CoordinatorAnnouncementDialog` (audience selector: All / BSIT / BSCS / BSIS + title + body → persists `StudentNotificationEntity` for every matching student + logs activity).
- **Placements & Partner HTEs**:
  - **Manage partner HTEs** action → opens `CoordinatorEstablishmentsDialog` (list of HTEs with placed student counts + inline Add/Edit HTE form with duplicate-name check).
  - **Required OJT hours** numeric input → validated (`> 0` and reasonable range), saved atomically alongside `PlacementEntity`, and triggers automatic `StudentNotificationEntity` (`NotificationTargets.HTE`).
  - Newly created student accounts automatically inherit `coordinatorSettings.defaultRequiredHours`.
- **Student Details**:
  - Segmented tabs (`Overview | Attendance | Evaluations`) backed by real student attendance rows (including `taskLog` & `supervisorNote`) and `InternEvaluationItem`.
  - **Send notice** action → opens single-student announcement dialog delivering straight to that student's notifications.
- **Program Reports**:
  - Dynamic Month picker modal + Program Scope picker modal → recalculates monthly hours, average per student, W1–W4 bar chart, attendance rate, evaluation average, and completion ratio from real Room records.
  - **Export program report** → opens `CoordinatorProgramReportPreviewDialog` with printable breakdown, **Copy summary** (clipboard), and **Share report** (native `ACTION_SEND`).
- **Profile & Settings**:
  - **Edit profile** → `EditCoordinatorProfileDialog` (updates `users.full_name` & `coordinator_settings.department`, refreshing `currentUser` immediately).
  - **Notifications** → `CoordinatorNotificationPrefsDialog` (3 persistent toggles, live `"X of 3 on ›"` counter).
  - **Program settings card** → `EditProgramSettingsDialog` (updates `academicTerm`, `defaultRequiredHours`, `programScope`).
  - **Language** row → static `"English (PH)"` informational row; `onOpenUnfinishedScreen` completely removed from Coordinator screens.
