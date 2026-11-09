# Functional Attendance & Multi-Role Data Architecture Plan

This plan details the functional implementation of the **Attendance** screen (`This month` & `History` views) with live check-in/time-out recording, interactive calendar and month navigation, real-time cross-screen synchronization (**Student Dashboard**, **OJT Progress**, **Reports**, and **Notifications**), and our recommended multi-role cloud database architecture for **Students**, **Site Supervisors**, and **OJT Coordinators**.

---

## User Review & Critical Decisions

> [!IMPORTANT]
> **Multi-Role Database Recommendation: Firebase Cloud Firestore (Recommended) vs. Supabase**
> Because **CICSTrack** serves three distinct roles (**Student**, **Site Supervisor**, and **OJT Coordinator**), your database must support real-time cross-device synchronization, role-based access control, and offline resilience when students clock in on-site.

| Criteria | **Firebase Firestore (Recommended)** | **Supabase (PostgreSQL)** | **Local Room SQLite** |
| :--- | :--- | :--- | :--- |
| **Multi-Role Real-Time Sync** | **Native (`snapshots()` Flow)**: When a student records Time In/Out, the Supervisor sees it immediately; when approved, the Student's Attendance & Notifications update live. | Requires manual Realtime WebSocket channel subscriptions and custom Ktor client configuration. | Device-only; Supervisors and Coordinators cannot view or verify student logs from their own devices. |
| **Setup in AI Studio** | **1-Click Native Provisioning**: Automatically provisions Firestore Enterprise + Google Sign-In (`CredentialManager`) with zero external API keys needed. | Requires creating an external Supabase project and manually pasting `SUPABASE_URL` and `SUPABASE_ANON_KEY` into Secrets. | Pre-configured locally, but no cloud backend or multi-user support. |
| **Offline Support for Students** | **Built-in Offline Persistence**: Students can record Time In/Out even with weak mobile data at their training site; logs sync automatically when back online. | No built-in offline write queue on Android without custom local caching code. | Works offline only, no cloud sync. |
| **Role Security (`Student` / `Supervisor` / `Coordinator`)** | **Declarative `firestore.rules`**: Enforces that students can only create/update their own logs, supervisors can verify assigned trainees, and coordinators can audit program-wide progress. | Uses PostgreSQL Row-Level Security (RLS) policies managed in an external dashboard. | None. |

- **Confirmed Decision 1 (Live Time Recording)**: Tapping the primary action button on the Attendance screen records the live current timestamp (`Time in` or `Time out`), calculates completed shift hours (accounting for the 1-hour break), and updates the daily status.
- **Confirmed Decision 2 (Interactive Calendar & Month Switching)**: Tapping any date cell on the `This month` calendar inspects that date's attendance record (Time in, Time out, verification status, and location), while tapping `‹` / `›` in both `This month` and `History` navigates across months (`September 2026`, `October 2026`, `November 2026`).
- **Confirmed Decision 3 (Live Cross-Screen Sync)**: Recording attendance immediately recalculates total logged hours, remaining hours, completion percentage, weekly bar chart totals, detailed records, and generates a live notification in the Notification Center.
- **Database Strategy Choice**: We recommend **Firebase Cloud Firestore** for multi-role persistence, paired with a reactive repository layer so all attendance interactions work seamlessly and sync in real time.

---

## 1. Overview & Core Concept

- **What It Does**: Transforms the static **Attendance** screen into a live, interactive OJT time-tracking system connected to a centralized state and repository layer.
- **Target Audience / Persona**:
  - **OJT Students** clocking in/out at their Host Training Establishment, inspecting daily calendar logs, and tracking verified hours.
  - **Site Supervisors & OJT Coordinators** (future role views) reviewing and approving submitted daily time records.
- **Key Value**: Eliminates manual paper DTRs (Daily Time Records) by capturing live timestamps, verifying training site placement, and keeping the student's dashboard, milestone progress, reports, and notifications automatically in sync.

---

## 2. User Experience & Visual Design

- **Key User Flows**:
  1. **Live Time In / Time Out Flow**:
     - When checked in for today (`Nov 24`, `Time in: 8:02 AM`, `Time out: Not yet recorded`), tapping **`Record time out →`** captures the current live time (or completes the 8-hour shift for today), updates `Time out` from `Not yet recorded` to the recorded timestamp, increments `Present` days and total OJT hours (`120` → `128 hours`), and changes the button state to a completed/checked-out confirmation (with the ability to start a new check-in on the next unrecorded training day).
     - If the user selects an unrecorded working day on the calendar, the button dynamically adapts to **`Record time in →`**, allowing live check-in for that day.
  2. **Interactive Calendar Selection (`This month` Tab)**:
     - Tapping any day on the calendar moves the `#245FF2` active selection pill to that date.
     - The summary card below the calendar dynamically updates its heading (e.g., `Today · Nov 24`, `Fri · Nov 20`, `Mon · Nov 23`) and displays that specific date's `Time in`, `Time out`, and verification status (`Verified`, `Pending supervisor approval`, or `No record yet`).
     - Tapping the `‹` and `›` arrows in the calendar header switches between months (`October 2026` ↔ `November 2026` ↔ `December 2026`) with accurate weekday alignment and monthly `Present` / `Absent` / `Pending` counters.
  3. **Interactive `History` Tab & Month Filtering**:
     - Tapping `‹` and `›` on the `History` month bar cycles through past months (`October 2026`, `September 2026`, `November 2026`), dynamically updating the `Present`, `Absent`, and `Attendance %` overview cards and the `Daily records` list below.
  4. **Real-Time Cross-Screen Synchronization**:
     - **Student Dashboard**: Reflects the updated `Today's attendance` status (`You're checked in` vs. `Shift completed`), live `Time in` / `Time out`, and updated `YOUR TRAINING PROGRESS` (`hours / 480 hours`, progress bar fill, and `% complete`).
     - **OJT Progress**: Updates the circular donut chart percentage, `Completed` hours card, `Remaining` hours card, and milestone completion states.
     - **Reports (`Summary` & `Detailed records`)**: Updates `hours logged`, `days present`, the `Week 4` bar height in `Hours by week`, and prepends the newly completed shift to `Detailed records` with working `Next records` / `Previous` pagination.
     - **Notifications**: Pushes a new unread notification (e.g., `Time out recorded · Your attendance was recorded at ...`) and increments the unread counter badge.

- **Visual Identity & Theme**:
  - Preserves the exact **CICSTrack** Figma visual system:
    - *Background*: `#F6F9FF` (`DashboardBg`)
    - *Primary Brand Accent*: `#245FF2` (`OnboardingBrandBlue`)
    - *Dark Navy Hero Card*: `#09245C` (`DashboardProgressCardBg`)
    - *Verified Emerald Accent*: `#168565` (`DashboardCheckInGreen`) & `#E9F7F1` (`HistoryPresentBadgeBg`)
    - *Typography*: Bundled `Inter` font family across all weights (`Regular`, `Medium`, `SemiBold`, `Bold`).

---

## 3. Key Product Decisions & Trade-Offs

- **Decision 1: Multi-Role Cloud Backend with Firebase Firestore**
  - *Chosen Approach*: Use **Firebase Cloud Firestore** (with a clean repository abstraction) so attendance records are structured with `studentId`, `supervisorId`, `companyId`, `dateIso`, `timeIn`, `timeOut`, `hoursLogged`, and `verificationStatus` (`VERIFIED`, `PENDING`, `IN_PROGRESS`).
  - *Why*: Allows seamless expansion to the **Site Supervisor** and **OJT Coordinator** screens without rewriting the data layer, while giving students instant UI responsiveness and offline support.
  - *Alternatives Considered*: Supabase (requires manual external setup and custom API key management) and Room-only (cannot share records across Student, Supervisor, and Coordinator devices).
- **Decision 2: Single Source of Truth State Store in ViewModel**
  - *Chosen Approach*: Centralize all OJT attendance logs, monthly calendars, calculated hours, and notifications in a shared reactive `StateFlow` inside `CicstrackViewModel` backed by the repository.
  - *Why*: Guarantees zero lag and zero screen flicker when navigating between **Home**, **Attendance**, **OJT Progress**, **Reports**, and **Notifications**.

---

## 4. Technical Architecture & Data Strategy *(Technical Reference)*

### Architecture & Component Diagram

```
┌───────────────────────────────────────────────────────────────────────────┐
│                         CICSTrack Multi-Role Data Layer                   │
│  ┌─────────────────────────────────────────────────────────────────────┐  │
│  │ AttendanceRepository (Firestore Multi-Role Schema + Seeded OJT Data)│  │
│  │  • users/{uid} (role: STUDENT | SUPERVISOR | COORDINATOR)           │  │
│  │  • attendance_records/{recordId} (date, timeIn, timeOut, status)    │  │
│  │  • notifications/{notificationId} (title, body, timestamp, unread)  │  │
│  └──────────────────────────────────┬──────────────────────────────────┘  │
└─────────────────────────────────────┼─────────────────────────────────────┘
                                      │ Kotlin StateFlow<CicstrackUiState>
                                      ▼
┌───────────────────────────────────────────────────────────────────────────┐
│                            CicstrackViewModel                             │
│  • selectedMonth / selectedDate         • recordTimeIn() / recordTimeOut()│
│  • monthlyTotals (Present/Absent/Pend)  • selectCalendarDate(day)         │
│  • totalHoursLogged / remainingHours    • switchMonth(delta)              │
│  • weeklyHoursBreakdown                 • markAllNotificationsRead()      │
└───────┬──────────────────┬──────────────────┬───────────────────┬─────────┘
        │                  │                  │                   │
        ▼                  ▼                  ▼                   ▼
┌───────────────┐  ┌───────────────┐  ┌───────────────┐  ┌──────────────────┐
│   Attendance  │  │    Student    │  │ OJT Progress  │  │   Notifications  │
│     Screen    │  │   Dashboard   │  │   & Reports   │  │      Screen      │
│ • This Month  │  │ • Progress    │  │ • Donut Chart │  │ • All / Unread   │
│ • History Tab │  │ • Today Card  │  │ • Weekly Bars │  │ • Live Feed      │
│ • Time In/Out │  │ • Activity    │  │ • Log Paging  │  │ • Mark All Read  │
└───────────────┘  └───────────────┘  └───────────────┘  └──────────────────┘
```

### Data Model & State

- **`AttendanceRecord`**:
  - `id: String` (e.g., `"2026-11-24"`)
  - `studentId: String` (`"22-12345"`)
  - `studentName: String` (`"Juan Dela Cruz"`)
  - `companyName: String` (`"Tech Solutions Inc."`)
  - `supervisorName: String` (`"Engr. Maria Santos"`)
  - `yearMonth: String` (`"2026-11"`, `"2026-10"`, `"2026-09"`)
  - `dayOfMonth: Int`
  - `displayDate: String` (e.g., `"Today · Nov 24"`, `"Fri, Oct 30"`)
  - `reportDate: String` (e.g., `"Nov 24, 2026"`)
  - `timeIn: String?` (e.g., `"8:02 AM"`)
  - `timeOut: String?` (e.g., `"5:02 PM"` or `null` when not yet recorded)
  - `hoursLogged: Int` (e.g., `8` when completed, `0` while in progress)
  - `status: AttendanceStatus` (`VERIFIED`, `PENDING`, `CHECKED_IN`, `ABSENT`)

### Interactive Component & State Mapping

1. **`AttendanceScreen` (`This month` tab)**:
   - **Month Navigation (`‹   ›`)**: Calls `viewModel.onChangeCalendarMonth(-1)` / `(+1)` to switch between `October 2026` and `November 2026`, updating the calendar grid and `Present` / `Absent` / `Pending` cards.
   - **Calendar Day Cell Tap**: Calls `viewModel.onSelectCalendarDay(day)`, moving the blue selection pill to that day and updating the detail card below with that day's `Time in`, `Time out`, and status.
   - **`Record time out →` / `Record time in →` Button**: Calls `viewModel.onRecordAttendanceAction()`, capturing the current formatted local time, updating the selected day's record, recalculating total OJT hours (`120` → `128`), and adding a new notification to the top of the `Today` notifications list.
2. **`AttendanceScreen` (`History` tab)**:
   - **History Month Bar (`‹  October 2026  ›`)**: Cycles through historical months (`October 2026`, `September 2026`, `November 2026`), updating the `Present`, `Absent`, `Attendance %` cards and the `Daily records` list.
3. **`ReportsScreen` (`Summary` & `Detailed records`)**:
   - Dynamically reads `totalHoursLogged`, `presentDaysCount`, weekly bar heights, and paginated `Detailed records` (`1–4 of N records` with working `Next records` / `Previous records` pagination).
