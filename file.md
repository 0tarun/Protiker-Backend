Here is your complete Case Log frontend prompt. Copy and paste the entire block.

---

```
You are a senior React.js UI/UX engineer. Build the complete
frontend for "Protiker" Feature 4 — Case Log (কেস লগ).
This feature is the personal legal diary of a citizen —
every chat session, document, and NGO contact is tracked
in one organized timeline.

Read every section fully before writing any code.
This prompt is fully self-contained and connects to all
existing pages (chat, dashboard, documents, help finder).

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
PROJECT CONTEXT — WHAT IS ALREADY BUILT
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

Already built and must be consistent with:
  /chat           → ChatPage.jsx
  /login          → LoginPage.jsx
  /signup         → SignupPage.jsx
  /dashboard      → DashboardPage.jsx + Sidebar.jsx
  /documents/*    → Document pages
  /help-finder/*  → Help Finder pages

This feature lives at:
  /case-log             → CaseLogPage.jsx
  /case-log/:caseId     → CaseDetailPage.jsx

Sidebar navigation item "কেস লগ" already exists
with FolderOpen icon. Make it active on these pages.

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
DESIGN SYSTEM — COPY EXACTLY
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

Colors (identical to all existing pages):
  --primary         : #1D9E75
  --primary-dark    : #0F6E56
  --primary-deeper  : #064E3B
  --primary-light   : #E1F5EE
  --primary-glow    : rgba(29,158,117,0.15)
  --amber           : #EF9F27
  --amber-light     : #FAEEDA
  --red             : #E24B4A
  --red-light       : #FCEBEB
  --blue            : #378ADD
  --blue-light      : #E6F1FB
  --green-soft      : #EAF3DE
  --purple          : #7C3AED
  --purple-light    : #F3E8FF
  --text-primary    : #1C1B1A
  --text-secondary  : #4A4845
  --text-muted      : #888780
  --bg-page         : #F4F6F8
  --bg-surface      : #FFFFFF
  --border          : rgba(0,0,0,0.08)
  --shadow-sm       : 0 1px 4px rgba(0,0,0,0.06)
  --shadow-md       : 0 4px 16px rgba(0,0,0,0.08)
  --shadow-lg       : 0 8px 32px rgba(0,0,0,0.12)

Typography:
  Bengali : 'Hind Siliguri', sans-serif (400,500,600)
  UI      : 'Inter', sans-serif (400,500,600)

Layout (same as dashboard, documents, help finder):
  Sidebar : 260px fixed left
  Content : margin-left 260px, padding 32px 40px
  Min-width: 1024px, desktop only

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
CASE DATA STRUCTURE
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

A "case" in Protiker is a saved chat_session with:
  - Auto-generated title from Proti
  - Legal category + severity
  - Case status (5 stages)
  - Linked documents (from Document Automator)
  - Linked NGO contacts (from Help Finder)
  - Timeline events (every action recorded)
  - Optional deadline
  - Shareable link

Case status stages (in order):
  1. identified    → "সমস্যা চিহ্নিত"
  2. notice_sent   → "নোটিশ পাঠানো হয়েছে"
  3. office_visited→ "অফিসে গেছি"
  4. legal_action  → "আইনি ব্যবস্থা নেওয়া হয়েছে"
  5. resolved      → "সমাধান হয়েছে"

Timeline event types:
  chat_started      → "চ্যাট শুরু হয়েছে"
  document_created  → "দলিল তৈরি হয়েছে"
  center_contacted  → "সংস্থায় যোগাযোগ করা হয়েছে"
  status_changed    → "স্ট্যাটাস পরিবর্তন হয়েছে"
  note_added        → "নোট যোগ করা হয়েছে"
  pdf_downloaded    → "PDF ডাউনলোড করা হয়েছে"
  deadline_set      → "সময়সীমা নির্ধারণ করা হয়েছে"

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
PAGE 1 — CASE LOG LIST PAGE
Route: /case-log
File : src/pages/CaseLogPage.jsx
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

Uses existing Sidebar (active: "কেস লগ").
Main content area: padding 32px 40px, bg #F4F6F8.

TOP BAR:
  Display: flex, justify-content: space-between,
           align-items: flex-start
  Margin-bottom: 28px

  Left side:
    Page title: "আমার কেস লগ"
      Hind Siliguri 24px weight 600 #1C1B1A
    Subtitle: "আপনার সকল আইনি সমস্যার রেকর্ড"
      Hind Siliguri 14px #4A4845, margin-top: 4px

  Right side (flex, gap: 12px):
    Search input:
      Width: 240px
      Background: white
      Border: 1.5px solid rgba(0,0,0,0.10)
      Border-radius: 10px
      Padding: 9px 14px 9px 38px
      Font: Hind Siliguri 14px
      Placeholder: "কেস খুঁজুন..."
      Icon: Search (lucide, 15px, #888780) absolute left
      Focus: border #1D9E75, glow shadow

    "+ নতুন কেস" button:
      Background: linear-gradient(135deg,#1D9E75,#0F6E56)
      Color: white, border: none
      Border-radius: 10px, padding: 9px 20px
      Font: Hind Siliguri 14px weight 500
      Icon: Plus (lucide, 16px) left
      Box-shadow: 0 4px 14px rgba(29,158,117,0.30)
      Hover: deeper gradient, translateY(-1px)
      On click: opens NewCaseModal

STATS ROW (4 cards, gap 16px, margin-bottom: 28px):
  Same style as dashboard stats.
  Padding: 16px 20px each.

  Stat 1: total cases     | "মোট কেস"    | FolderOpen
    Icon bg: #E1F5EE, color: #1D9E75
  Stat 2: active cases    | "চলমান"      | Activity
    Icon bg: #FAEEDA, color: #EF9F27
  Stat 3: resolved cases  | "সমাধান"     | CheckCircle
    Icon bg: #EAF3DE, color: #639922
  Stat 4: total docs      | "মোট দলিল"   | FileText
    Icon bg: #E6F1FB, color: #378ADD

  Value: Inter 24px weight 700 #1C1B1A
  Label: Hind Siliguri 13px #4A4845
  Count-up animation on mount (same as dashboard).

FILTER + SORT ROW:
  Display: flex, justify-content: space-between,
           align-items: center
  Margin-bottom: 16px

  Left — status filter tabs:
    Background: white
    Border: 1px solid rgba(0,0,0,0.08)
    Border-radius: 10px
    Padding: 4px, display: inline-flex, gap: 4px

    Tabs:
      "সব কেস" (default active)
      "চলমান"
      "নোটিশ পাঠানো"
      "আইনি ব্যবস্থা"
      "সমাধান"

    Active tab:
      Background: #1D9E75, color: white
      Border-radius: 7px, padding: 6px 14px
      Hind Siliguri 13px weight 500

    Inactive tab:
      Transparent, #4A4845, padding: 6px 14px
      Hind Siliguri 13px
      Hover: background #F4F6F8

  Right — sort + view toggle:
    Sort dropdown:
      "সর্বশেষ ▾" Inter 13px
      White bg, border, border-radius: 8px
      Padding: 7px 12px
      Options: সর্বশেষ | পুরনো | গুরুত্ব | শ্রেণী

    View toggle (2 buttons):
      List view icon  (LayoutList lucide)
      Cards view icon (LayoutGrid lucide)
      Both: 36px × 36px, border-radius: 8px
      Active: bg #E1F5EE, color #1D9E75
      Inactive: bg white, border, color #888780

CASE CARDS GRID (default: list view):

  LIST VIEW:
    Flex column, gap: 12px

    Each case card:
      Background: white
      Border: 1px solid rgba(0,0,0,0.07)
      Border-radius: 16px
      Padding: 20px 24px
      Cursor: pointer
      Transition: all 200ms ease
      Display: flex, align-items: center, gap: 20px

      Hover:
        Border-color: rgba(29,158,117,0.25)
        Box-shadow: shadow-md
        Transform: translateX(4px)

      FAR LEFT — severity indicator:
        4px wide × full height bar
        Position: absolute, left: 0, top: 0,
                  bottom: 0, border-radius: 16px 0 0 16px
        Colors:
          low:      #1D9E75
          moderate: #EF9F27
          serious:  #E24B4A
          urgent:   #7C3AED (purple, most serious)

      LEFT — case icon:
        48px × 48px, border-radius: 14px
        Icon: Scale (lucide, 22px)
        Color + bg from category:
          শ্রম অধিকার: bg #E1F5EE, icon #1D9E75
          বাড়িভাড়া: bg #E6F1FB, icon #378ADD
          পারিবারিক সহিংসতা: bg #FCEBEB, icon #E24B4A
          ভোক্তা অধিকার: bg #FAEEDA, icon #EF9F27
          জমি ও সম্পত্তি: bg #EAF3DE, icon #639922
          পুলিশ ও গ্রেফতার: bg #F3E8FF, icon #7C3AED

      MIDDLE (flex: 1):
        Top row (flex, space-between):
          Case title:
            Hind Siliguri 15px weight 600 #1C1B1A
          Status pill:
            Border-radius: 100px, padding: 3px 12px
            Inter 11px weight 500

            identified:
              bg #F4F6F8, color #4A4845
              text: "সমস্যা চিহ্নিত"
            notice_sent:
              bg #E6F1FB, color #185FA5
              text: "নোটিশ পাঠানো"
            office_visited:
              bg #FAEEDA, color #854F0B
              text: "অফিসে গেছি"
            legal_action:
              bg #F3E8FF, color #5B21B6
              text: "আইনি ব্যবস্থা"
            resolved:
              bg #E1F5EE, color #0F6E56
              text: "✓ সমাধান হয়েছে"

        Middle row (flex, gap: 16px, margin-top: 6px):
          Category tag:
            bg #F4F6F8, border-radius: 100px
            padding: 2px 10px
            Hind Siliguri 11px #888780

          Severity pill:
            low:      bg #EAF3DE, color #3B6D11
                      text: "সাধারণ"
            moderate: bg #FAEEDA, color #854F0B
                      text: "মাঝারি"
            serious:  bg #FCEBEB, color #A32D2D
                      text: "গুরুতর"
            urgent:   bg #F3E8FF, color #5B21B6
                      text: "জরুরি"

          Date: Calendar icon (12px, #888780)
            + date in Bengali format
            Inter 12px #888780

        Bottom row (flex, gap: 16px, margin-top: 8px):
          Documents count:
            FileText icon (12px, #378ADD)
            "৩টি দলিল" Inter 12px #378ADD

          NGO contacts:
            Building2 icon (12px, #EF9F27)
            "২টি সংস্থা" Inter 12px #888780

          Timeline events:
            Activity icon (12px, #888780)
            "৭টি ঘটনা" Inter 12px #888780

          If deadline exists:
            Clock icon (12px)
            text + color based on urgency:
              >30 days: #888780 "৪৫ দিন বাকি"
              7-30 days: #EF9F27 "১৫ দিন বাকি"
              <7 days: #E24B4A "৩ দিন বাকি!"
              overdue: #E24B4A weight 600 "মেয়াদ শেষ!"

      RIGHT — arrow + actions:
        Display: flex, align-items: center, gap: 8px

        3-dot menu button (MoreVertical, 16px, #888780):
          Dropdown on click:
            "বিস্তারিত দেখুন" (Eye)
            "শেয়ার করুন" (Share2)
            "স্ট্যাটাস পরিবর্তন" (RefreshCw)
            "কেস আর্কাইভ করুন" (Archive)
            "কেস মুছুন" (Trash2) — red

        ChevronRight (16px, #888780)

  CARDS VIEW (grid):
    Grid: repeat(3, 1fr), gap: 18px

    Each card:
      Background: white
      Border: 1px solid rgba(0,0,0,0.07)
      Border-radius: 16px
      Overflow: hidden
      Cursor: pointer
      Transition: all 200ms ease

      Hover:
        Transform: translateY(-4px)
        Box-shadow: shadow-lg

      Top color strip (8px height):
        Background: severity color
          low: #1D9E75 | moderate: #EF9F27
          serious: #E24B4A | urgent: #7C3AED

      Card body (padding: 18px):
        Icon + status row (flex, space-between):
          Icon: 40px circle, category color
          Status pill (same as list view)

        Title: Hind Siliguri 15px weight 600
          margin-top: 12px, line-height: 1.4

        Category + date row: margin-top: 8px

        PROGRESS INDICATOR (margin-top: 14px):
          5-step progress dots
          Each dot: 8px circle, gap: 4px
          Connected by 2px line

          Completed: filled, #1D9E75
          Current: filled, pulsing, current color
          Future: empty, #D1D5DB

          Labels under each dot (Inter 9px #888780):
            চিহ্নিত | নোটিশ | অফিস | আইনি | সমাধান

        Stats row (flex, gap: 12px, margin-top: 14px):
          FileText + count | Building2 + count

DEADLINE ALERT BANNER:
  Show at top of page (above stats row) if ANY case
  has deadline within 7 days. Dismissed per session.

  Background: linear-gradient(135deg,
    rgba(226,75,74,0.08), rgba(226,75,74,0.04))
  Border: 1px solid rgba(226,75,74,0.25)
  Border-radius: 14px
  Padding: 14px 20px
  Display: flex, align-items: center,
           justify-content: space-between
  Margin-bottom: 20px

  Left:
    AlertCircle icon (18px, #E24B4A) +
    "সময়সীমার সতর্কতা"
    Inter 14px weight 600 #A32D2D

    Sub: "আপনার ১টি কেসের সময়সীমা ৩ দিনের মধ্যে
          শেষ হয়ে যাবে।"
    Hind Siliguri 13px #7F1D1D, margin-top: 4px

  Right:
    "কেস দেখুন" button — red border, red text
    "×" dismiss button

  ANIMATION:
    @keyframes alertPulse:
      0%,100% { border-color: rgba(226,75,74,0.25); }
      50%     { border-color: rgba(226,75,74,0.60); }
    Duration: 2s infinite

EMPTY STATE (when no cases):
  Centered, padding: 80px 0

  Illustration: FolderOpen (lucide, 72px)
    Color: rgba(0,0,0,0.10)

  Heading: "কোনো কেস লগ নেই"
    Hind Siliguri 20px weight 500 #888780

  Sub: "Proti-র সাথে কথা বলুন এবং কেস লগে সেভ করুন"
    14px #888780, margin-top: 8px

  Two buttons (flex, gap: 12px, justify-content: center):
    Primary: "Proti-র সাথে কথা বলুন" → navigate /chat
    Secondary: "+ ম্যানুয়াল কেস তৈরি করুন" → modal

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
NEW CASE MODAL — NewCaseModal.jsx
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

Triggered by "+ নতুন কেস" button.
For creating a case manually without a chat session.

Modal overlay:
  Position: fixed, inset: 0
  Background: rgba(0,0,0,0.50)
  Z-index: 1000
  Display: flex, align-items: center,
           justify-content: center

  ANIMATION:
    @keyframes overlayIn:
      from { opacity: 0; }
      to   { opacity: 1; }
    Duration: 200ms ease-out

Modal card:
  Background: white
  Border-radius: 20px
  Width: 480px
  Box-shadow: shadow-lg
  Padding: 32px

  ANIMATION:
    @keyframes modalIn:
      from { opacity: 0; transform: scale(0.94)
             translateY(16px); }
      to   { opacity: 1; transform: scale(1)
             translateY(0); }
    Duration: 300ms ease-out

  Header:
    Title: "নতুন কেস তৈরি করুন"
      Hind Siliguri 20px weight 600 #1C1B1A
    Close button: X (lucide) top-right, 32px circle

  Fields:

    Case title:
      Label: "কেসের শিরোনাম *"
      Placeholder: "যেমন: বেতন না পাওয়া — ABC Garments"
      Hind Siliguri 15px input

    Category dropdown:
      Label: "আইনি শ্রেণী *"
      All 10 categories from legal_categories table
      Styled select

    Severity selector (4 pill buttons, 2×2 grid):
      Label: "গুরুত্বের মাত্রা *"
      Each pill selectable:
        low:      "সাধারণ" — green
        moderate: "মাঝারি" — amber
        serious:  "গুরুতর" — red
        urgent:   "জরুরি"  — purple
      Selected: filled bg, white text
      Unselected: light bg, colored text

    Problem description:
      Label: "সমস্যার বিবরণ (ঐচ্ছিক)"
      Textarea, min-height: 90px
      Placeholder: "সংক্ষেপে সমস্যাটা বলুন..."

    Deadline (optional):
      Label: "সময়সীমা (ঐচ্ছিক)"
      Date input
      Hint: "যদি আইনি সময়সীমা থাকে"

  Footer (flex, gap: 10px):
    Cancel: white border button
    "কেস তৈরি করুন": green gradient button

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
PAGE 2 — CASE DETAIL PAGE
Route: /case-log/:caseId
File : src/pages/CaseDetailPage.jsx
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

Uses existing Sidebar (active: "কেস লগ").
This is the most important and visually rich page.

LAYOUT:
  Main area: padding 32px 40px
  Two-column grid:
    grid-template-columns: 1fr 380px
    gap: 28px
    align-items: start

LEFT COLUMN (flex: 1):

  BACK + HEADER:
    Back row:
      ChevronLeft + "কেস লগে ফিরুন"
      Inter 14px #4A4845, cursor pointer
      Hover: color #1D9E75
      Margin-bottom: 20px

    Case header card:
      Background: white
      Border-radius: 20px
      Overflow: hidden
      Box-shadow: shadow-sm

      Top severity banner (56px height):
        Background: severity gradient
          low:      linear-gradient(135deg,#1D9E75,#0F6E56)
          moderate: linear-gradient(135deg,#EF9F27,#B45309)
          serious:  linear-gradient(135deg,#E24B4A,#991B1B)
          urgent:   linear-gradient(135deg,#7C3AED,#4C1D95)

        Decorative circle: 100px, top -20px right -20px
          rgba(255,255,255,0.08), blur 0

      Content (padding: 20px 24px 24px):
        Top row (flex, space-between, align-start):
          Left:
            Category icon (44px circle, category color)
            Case title beside it:
              Hind Siliguri 20px weight 600 #1C1B1A
              margin-left: 14px
          Right:
            Status selector dropdown:
              Current status shown as colored pill
              Click → dropdown with all 5 stages
              On select: update case + add timeline event

            Share button:
              Share2 (lucide, 16px)
              36px × 36px, border, border-radius: 8px
              Hover: border #1D9E75, color #1D9E75
              On click: copy share link to clipboard

        Meta row (flex, gap: 20px, margin-top: 14px):
          Category tag
          Severity pill
          Date created
          If deadline: deadline indicator

        Problem preview (margin-top: 14px):
          Background: #F8F9FA
          Border-radius: 10px
          Padding: 14px 16px
          Border-left: 3px solid category color

          "সমস্যার বিবরণ:"
          Inter 11px #888780 uppercase, margin-bottom 6px

          First 200 chars of original chat problem
          Hind Siliguri 14px #1C1B1A line-height: 1.7

          "সম্পূর্ণ চ্যাট দেখুন →" link
          Inter 12px #1D9E75

  PROGRESS TRACKER (margin-top: 20px):
    White card, border-radius: 16px, padding: 24px

    Title: "কেসের অগ্রগতি"
      Hind Siliguri 16px weight 600 #1C1B1A

    5-step horizontal progress bar:
      Full width, margin-top: 20px

      Steps connected by horizontal line.
      Line: 2px, #E5E7EB between steps
      Completed line segments: #1D9E75

      Each step node:
        32px × 32px circle
        Completed: bg #1D9E75, white check icon
        Current: bg white, border 2px status color,
                 status color icon, pulsing glow
        Future: bg #F4F6F8, #D1D5DB border,
                gray icon

        Below each node:
          Step label in Hind Siliguri 12px
          Completed: #0F6E56 weight 500
          Current: status color weight 500
          Future: #888780

        Below label (if completed):
          Date in Inter 10px #888780

      Steps:
        1. "সমস্যা চিহ্নিত"  — FolderOpen icon
        2. "নোটিশ পাঠানো"   — Send icon
        3. "অফিসে গেছি"     — Building2 icon
        4. "আইনি ব্যবস্থা"  — Scale icon
        5. "সমাধান হয়েছে"  — CheckCircle icon

    Current step description (below tracker):
      Background: light bg of current status color
      Border-radius: 10px, padding: 14px
      Margin-top: 16px

      "পরবর্তী পদক্ষেপ:" Inter 12px #888780
      Suggested next action: Hind Siliguri 14px
        identified:     "মালিককে লিখিত নোটিশ পাঠান।
                         দলিল তৈরি করতে ক্লিক করুন।"
        notice_sent:    "মালিকের জবাবের জন্য অপেক্ষা করুন।
                         ৭ কার্যদিবসের মধ্যে জবাব না পেলে
                         শ্রম আদালতে যান।"
        office_visited: "আদালতে আবেদনপত্র দাখিল করুন।"
        legal_action:   "আদালতের পরবর্তী তারিখ মনে রাখুন।"
        resolved:       "আপনার সমস্যা সমাধান হয়েছে! 🎉"

    Status change button (if not resolved):
      Full width, white border
      "পরবর্তী ধাপে যান →"
      Hind Siliguri 14px weight 500
      Color + border: next step color
      On click: update to next status

  TIMELINE (margin-top: 20px):
    White card, border-radius: 16px, padding: 24px

    Header row (flex, space-between):
      "ঘটনার ইতিহাস"
        Hind Siliguri 16px weight 600 #1C1B1A
      "+ নোট যোগ করুন" button:
        Inter 13px #1D9E75, cursor pointer
        PenLine icon (lucide, 14px)
        On click: opens inline note input

    Timeline container (margin-top: 20px):
      Position: relative

      Vertical line:
        Position: absolute, left: 19px, top: 0, bottom: 0
        Width: 2px
        Background: linear-gradient(
          to bottom,
          #1D9E75,
          rgba(29,158,117,0.10))

      Each timeline event:
        Display: flex, gap: 16px
        Margin-bottom: 20px
        Position: relative

        Node (left side):
          40px × 40px circle
          Position: relative, z-index: 1
          Background: white
          Border: 2px solid event color
          Display: flex, align-items: center,
                   justify-content: center
          Icon: 16px, event color

          Event type → icon + color:
            chat_started:
              MessageCircle, #1D9E75, border #1D9E75
            document_created:
              FileText, #378ADD, border #378ADD
            center_contacted:
              Building2, #EF9F27, border #EF9F27
            status_changed:
              RefreshCw, #7C3AED, border #7C3AED
            note_added:
              StickyNote, #888780, border #888780
            pdf_downloaded:
              Download, #1D9E75, border #1D9E75
            deadline_set:
              Clock, #E24B4A, border #E24B4A

        Content (flex: 1):
          White bg, border-radius: 12px
          Border: 1px solid rgba(0,0,0,0.07)
          Padding: 14px 16px

          Top row (flex, space-between):
            Event title:
              Hind Siliguri 14px weight 500 #1C1B1A
            Date/time:
              Inter 11px #888780

          Event description (margin-top: 6px):
            Hind Siliguri 13px #4A4845
            Line-height: 1.6

          Event-specific content:
            document_created:
              Small document card with name + download
              button (same style as Documents page)

            center_contacted:
              NGO name badge + contact method used
              Background: #FAEEDA, border-radius: 8px
              Padding: 6px 12px

            note_added:
              Note text in italic Hind Siliguri 14px
              Edit icon (pencil, 12px) on hover
              Editable inline on click

            status_changed:
              "পূর্ববর্তী: X → নতুন: Y"
              Arrow icon between two status pills

          If note_added: delete icon on hover (Trash2)

    ADD NOTE inline form (appears below timeline
    when "+ নোট যোগ করুন" is clicked):
      Background: #F8F9FA
      Border-radius: 12px, padding: 14px
      Border: 1.5px solid rgba(0,0,0,0.10)
      Margin-top: 8px

      Textarea:
        Background: white, border-radius: 10px
        Padding: 10px 14px, min-height: 80px
        Font: Hind Siliguri 14px
        Placeholder: "নোট লিখুন..."
        Auto-focus on appear

      Row (flex, gap: 8px, justify-content: flex-end,
           margin-top: 10px):
        Cancel: "বাতিল" Inter 13px #888780
        Save: "সেভ করুন" green bg Inter 13px

      ANIMATION:
        @keyframes noteFormIn:
          from { opacity: 0; transform: translateY(-8px); }
          to   { opacity: 1; transform: translateY(0); }
        Duration: 200ms ease-out

RIGHT COLUMN (380px):

  CASE ACTIONS CARD:
    Background: white
    Border-radius: 16px
    Padding: 20px
    Box-shadow: shadow-sm

    Title: "দ্রুত অ্যাকশন"
      Hind Siliguri 15px weight 600 #1C1B1A
      Margin-bottom: 16px

    Action buttons (flex column, gap: 10px):
      Each button:
        Display: flex, align-items: center, gap: 12px
        Width: 100%, padding: 12px 16px
        Border-radius: 12px, cursor: pointer
        Transition: all 150ms ease
        Text: Hind Siliguri 14px weight 500

      Button 1 — "Proti-কে জিজ্ঞেস করুন":
        Background: #E1F5EE, color: #0F6E56
        Icon: MessageCircle (20px, #1D9E75)
        Hover: bg #1D9E75, color white, icon white
        On click: navigate to /chat with case context
          localStorage: set protiker_case_context
          { caseId, title, category, problem }

      Button 2 — "নতুন দলিল তৈরি করুন":
        Background: #E6F1FB, color: #185FA5
        Icon: FilePlus (20px, #378ADD)
        Hover: bg #378ADD, color white
        On click: navigate to /documents/new
          with caseId as URL param

      Button 3 — "সংস্থা খুঁজুন":
        Background: #FAEEDA, color: #854F0B
        Icon: MapPin (20px, #EF9F27)
        Hover: bg #EF9F27, color white
        On click: navigate to /help-finder
          with category pre-filtered

      Button 4 — "PDF সারসংক্ষেপ":
        Background: #F4F6F8, color: #4A4845
        Icon: Download (20px, #888780)
        Hover: bg #1D9E75, color white

      Divider: 1px rgba(0,0,0,0.06)

      Button 5 — "শেয়ার লিংক কপি করুন":
        Background: white, border: 1px solid border
        Color: #4A4845
        Icon: Link (16px)
        On click: copy share URL + show "কপি হয়েছে ✓"
          for 2000ms

      Button 6 — "কেস আর্কাইভ করুন":
        Background: white, border: 1px solid border
        Color: #888780
        Icon: Archive (16px)

  DOCUMENTS CARD (margin-top: 20px):
    White card, border-radius: 16px, padding: 20px

    Header (flex, space-between):
      "সংযুক্ত দলিল"
        Hind Siliguri 15px weight 600 #1C1B1A
      "সব দেখুন" Inter 13px #1D9E75

    Document list (flex column, gap: 8px,
                   margin-top: 14px):

      Each document item:
        Display: flex, align-items: center, gap: 12px
        Background: #F8F9FA
        Border-radius: 10px, padding: 10px 14px
        Cursor: pointer
        Transition: bg 150ms
        Hover: bg #E1F5EE

        Icon: FileText (16px) in small circle
          36px, bg doc type color
        Name: Hind Siliguri 13px weight 500 #1C1B1A
          flex: 1, overflow: hidden
          text-overflow: ellipsis
          white-space: nowrap
        Download icon: Download (14px, #888780)
          Hover: color #1D9E75

    Empty: "কোনো দলিল নেই"
      Hind Siliguri 13px #888780, text-center, py: 8px
      "+ দলিল তৈরি করুন" link below

  CONTACTS CARD (margin-top: 20px):
    White card, border-radius: 16px, padding: 20px

    Header: "যোগাযোগ করা সংস্থা"

    Each contacted center:
      Display: flex, align-items: center, gap: 12px
      Padding: 10px 0
      Border-bottom: 1px solid rgba(0,0,0,0.06)

      Icon: center type icon (32px circle)
      Name: Hind Siliguri 13px weight 500
      Date: Inter 11px #888780
      Call button: Phone (14px, #1D9E75)
        On click: href tel:

    Empty: "এখনো কোনো সংস্থায় যোগাযোগ করা হয়নি"
      + "সংস্থা খুঁজুন" link

  DEADLINE CARD (margin-top: 20px):
    Only shown if deadline_date is set.

    Background based on urgency:
      >30 days: white, normal border
      7-30 days: #FFFBF0, amber border-left 3px
      <7 days: #FFF5F5, red border-left 3px
      overdue: #FCEBEB, red border-left 3px

    Border-radius: 16px, padding: 20px

    Top row (flex, space-between):
      Clock icon (20px, urgency color)
      "সময়সীমা" Hind Siliguri 15px weight 600
      Edit icon (pencil, 14px, #888780) → inline edit

    Days remaining display:
      Large number: Inter 36px weight 700
      Urgency color
      "দিন বাকি" / "দিন পার হয়ে গেছে"
      Hind Siliguri 14px

    Deadline date:
      Calendar icon + Bengali formatted date
      Inter 13px #888780

    Deadline note (if set):
      Hind Siliguri 13px #4A4845

    Remove deadline: "× সময়সীমা সরান"
      Inter 12px #888780, cursor pointer
      Hover: color #E24B4A

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
SHARE MODAL — ShareCaseModal.jsx
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

Triggered by share buttons.
Shows shareable link with copy + QR-like preview.

Width: 420px, same modal overlay style.

Content:
  Icon: Link2 (32px, #1D9E75) centered

  Title: "কেস শেয়ার করুন"
    Hind Siliguri 20px weight 600, centered

  Sub: "এই লিংকটি NGO কর্মী বা আইনজীবীকে দিন।
        তারা আপনার কেসের সারসংক্ষেপ দেখতে পাবেন।"
    Hind Siliguri 13px #4A4845, centered,
    margin-top: 8px

  Link box (margin-top: 20px):
    Background: #F4F6F8
    Border-radius: 10px, padding: 12px 16px
    Display: flex, gap: 8px, align-items: center

    Link text: Inter 13px #888780, flex: 1
      overflow: hidden, text-overflow: ellipsis
      e.g. "protiker.app/case/share/a7f3k2..."

    Copy button: "কপি করুন"
      Inter 12px weight 500 #1D9E75
      Cursor pointer
      On click: copy + change to "কপি হয়েছে ✓" 2s

  Privacy note:
    LockKeyhole (12px, #888780) +
    "শুধুমাত্র এই লিংক জানা মানুষ দেখতে পাবেন"
    Inter 12px #888780, margin-top: 12px, centered

  WhatsApp share button:
    Full width, bg #25D366, color white
    Border-radius: 12px, padding: 12px
    MessageCircle icon + "WhatsApp-এ শেয়ার করুন"
    Hind Siliguri 14px weight 500
    margin-top: 16px
    href: "https://wa.me/?text={encoded link}"

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
MOCK DATA — src/data/mockCaseLogs.js
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

export const mockCases = [
  {
    id          : "case-001",
    title       : "বেতন না পাওয়া — ABC Garments",
    category    : "শ্রম অধিকার",
    categorySlug: "labour",
    severity    : "serious",
    caseStatus  : "notice_sent",
    problem     : "আমি একজন শ্রমিক। আমার মালিক আমাকে
                   তিন মাস ধরে বেতন দিচ্ছেন না।
                   আমি কী করতে পারি?",
    createdAt   : "2026-06-07T10:30:00",
    deadlineDate: "2026-07-07",
    deadlineNote: "ঘটনার ১২ মাসের মধ্যে মামলা করতে হবে",
    shareToken  : "share-abc123",
    documents   : [
      {
        id    : "doc-001",
        name  : "বকেয়া বেতন দাবি নোটিশ",
        status: "downloaded",
        format: "pdf",
        iconBg   : "#E1F5EE",
        iconColor: "#1D9E75"
      }
    ],
    contacts: [
      {
        id         : 2,
        name       : "BLAST",
        type       : "ngo",
        contactedAt: "2026-06-09T14:00:00",
        method     : "phone"
      }
    ],
    timeline: [
      {
        id        : "evt-001",
        type      : "chat_started",
        title     : "Proti-র সাথে কথোপকথন শুরু",
        description: "শ্রম অধিকার বিষয়ে AI পরামর্শ
                      নেওয়া হয়েছে।",
        createdAt : "2026-06-07T10:30:00"
      },
      {
        id        : "evt-002",
        type      : "document_created",
        title     : "বকেয়া বেতন নোটিশ তৈরি হয়েছে",
        description: "Document Automator দিয়ে আইনি
                      নোটিশ তৈরি করা হয়েছে।",
        createdAt : "2026-06-08T11:20:00",
        documentId: "doc-001"
      },
      {
        id        : "evt-003",
        type      : "status_changed",
        title     : "স্ট্যাটাস আপডেট",
        description: "সমস্যা চিহ্নিত → নোটিশ পাঠানো",
        createdAt : "2026-06-08T15:00:00",
        oldStatus : "identified",
        newStatus : "notice_sent"
      },
      {
        id        : "evt-004",
        type      : "center_contacted",
        title     : "BLAST-এ যোগাযোগ করা হয়েছে",
        description: "ফোনে পরামর্শ নেওয়া হয়েছে।",
        createdAt : "2026-06-09T14:00:00",
        centerId  : 2,
        centerName: "BLAST"
      },
      {
        id        : "evt-005",
        type      : "note_added",
        title     : "নোট যোগ করা হয়েছে",
        description: "BLAST জানিয়েছে শ্রম আদালতে
                      সরাসরি আবেদন করতে পারি।",
        createdAt : "2026-06-09T15:30:00"
      }
    ]
  },
  {
    id          : "case-002",
    title       : "বাড়িভাড়া বিরোধ — মিরপুর",
    category    : "বাড়িভাড়া",
    categorySlug: "house-rent",
    severity    : "moderate",
    caseStatus  : "identified",
    problem     : "বাড়িওয়ালা আমাকে নোটিশ ছাড়াই
                   বের করে দিতে চাইছেন।",
    createdAt   : "2026-06-05T15:20:00",
    deadlineDate: null,
    deadlineNote: null,
    shareToken  : "share-def456",
    documents   : [
      {
        id    : "doc-002",
        name  : "অবৈধ উচ্ছেদ অভিযোগপত্র",
        status: "generated",
        format: "pdf",
        iconBg   : "#E6F1FB",
        iconColor: "#378ADD"
      }
    ],
    contacts: [],
    timeline: [
      {
        id        : "evt-006",
        type      : "chat_started",
        title     : "Proti-র সাথে কথোপকথন শুরু",
        description: "বাড়িভাড়া বিষয়ে পরামর্শ নেওয়া।",
        createdAt : "2026-06-05T15:20:00"
      },
      {
        id        : "evt-007",
        type      : "document_created",
        title     : "অভিযোগপত্র তৈরি হয়েছে",
        description: "ম্যাজিস্ট্রেট বরাবর অভিযোগপত্র।",
        createdAt : "2026-06-06T10:00:00",
        documentId: "doc-002"
      }
    ]
  },
  {
    id          : "case-003",
    title       : "ভোক্তা অধিকার — অনলাইন প্রতারণা",
    category    : "ভোক্তা অধিকার",
    categorySlug: "consumer-rights",
    severity    : "low",
    caseStatus  : "resolved",
    problem     : "অনলাইনে কেনা পণ্য নষ্ট ছিল,
                   ফেরত দিতে অস্বীকার করছে।",
    createdAt   : "2026-05-28T09:00:00",
    deadlineDate: null,
    deadlineNote: null,
    shareToken  : "share-ghi789",
    documents   : [],
    contacts    : [],
    timeline    : [
      {
        id        : "evt-008",
        type      : "chat_started",
        title     : "কথোপকথন শুরু",
        description: "ভোক্তা অধিকার পরামর্শ।",
        createdAt : "2026-05-28T09:00:00"
      },
      {
        id        : "evt-009",
        type      : "status_changed",
        title     : "কেস সমাধান হয়েছে",
        description: "সমস্যা চিহ্নিত → সমাধান হয়েছে",
        createdAt : "2026-06-01T16:00:00",
        oldStatus : "identified",
        newStatus : "resolved"
      }
    ]
  }
]

export const mockStats = {
  totalCases   : 3,
  activeCases  : 2,
  resolvedCases: 1,
  totalDocs    : 2
}

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
CONNECTIONS TO OTHER FEATURES
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

FROM CHAT PAGE → CASE LOG:
  When "কেস লগে সেভ করুন" button is clicked
  in ChatPage's StructuredResponse:

  1. localStorage.setItem('protiker_save_case',
     JSON.stringify({
       sessionId,
       title: structuredJson.category +
              " — সমস্যা",
       category: structuredJson.category,
       severity: structuredJson.severity,
       problem : messages[0].content
     }))

  2. After save API call succeeds:
     Add to case log list (optimistic update)
     Show success toast:
       "কেস লগে সেভ হয়েছে! দেখুন →"
       On click: navigate('/case-log')

FROM DOCUMENT AUTOMATOR → CASE LOG:
  When document is generated:
  If there is an active case context in localStorage:
    Automatically add timeline event:
      type: "document_created"
      Attach document to that case

  If no case context:
    Show prompt after generation:
      "এই দলিলটি কোনো কেসে যোগ করবেন?"
      Shows case list dropdown
      Or "নতুন কেস তৈরি করুন"

FROM HELP FINDER → CASE LOG:
  When "সারসংক্ষেপ পাঠান" is clicked in
  CenterDetailPage:
    Add to active case timeline:
      type: "center_contacted"
      centerId, centerName, contactedAt

FROM CASE LOG → CHAT:
  "Proti-কে জিজ্ঞেস করুন" button:
  1. localStorage.setItem('protiker_case_context',
     JSON.stringify({
       caseId,
       title,
       category,
       problem
     }))
  2. navigate('/chat')
  3. ChatPage reads this on mount and shows:
     Pre-filled banner: "কেস: {title} সম্পর্কে
     Proti-র সাথে কথা বলুন"

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
STATE MANAGEMENT
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

CaseLogContext (src/context/CaseLogContext.jsx):

{
  cases          : Case[],
  filteredCases  : Case[],
  selectedCase   : Case | null,
  activeFilter   : string,
  searchQuery    : string,
  sortBy         : string,
  viewMode       : "list" | "cards",
  isLoading      : boolean,
  showNewCaseModal: boolean,
  showShareModal : boolean
}

Actions:
  SET_CASES
  ADD_CASE
  UPDATE_CASE_STATUS
  ADD_TIMELINE_EVENT
  ADD_NOTE
  DELETE_NOTE
  SET_FILTER
  SET_SEARCH
  SET_SORT
  TOGGLE_VIEW
  OPEN_NEW_CASE_MODAL
  CLOSE_NEW_CASE_MODAL
  SET_DEADLINE

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
ALL ANIMATIONS — COMPLETE LIST
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

All in caselog.css. CSS keyframes only.

1. cardSlideIn    — case cards appear staggered
   @keyframes cardSlideIn:
     from { opacity: 0; transform: translateX(-12px); }
     to   { opacity: 1; transform: translateX(0); }
   Each card: delay index × 60ms, duration 250ms

2. overlayIn      — modal overlay fade
3. modalIn        — modal card scale + rise

4. timelineEventIn — timeline events appear
   @keyframes timelineEventIn:
     from { opacity: 0; transform: translateX(-8px); }
     to   { opacity: 1; transform: translateX(0); }
   Each event: delay index × 80ms, duration 250ms

5. progressFill   — progress line fills
   @keyframes lineFill:
     from { width: 0%; }
     to   { width: 100%; }
   Duration: 600ms ease-out
   Trigger on page mount

6. nodePulse      — current step node pulses
   @keyframes nodePulse:
     0%,100% { box-shadow: 0 0 0 0
               rgba(current-color, 0.4); }
     50%     { box-shadow: 0 0 0 8px
               rgba(current-color, 0); }
   Duration: 2s infinite

7. alertPulse     — deadline alert border pulses
8. noteFormIn     — note input slides in
9. countUp        — stat numbers count up
10. statusChange  — pill color transitions
    @keyframes statusFlash:
      0%   { transform: scale(1); }
      30%  { transform: scale(1.08); }
      100% { transform: scale(1); }
    Duration: 400ms ease-out
    Trigger when status changes

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
FILE STRUCTURE
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

src/
├── pages/
│   ├── CaseLogPage.jsx
│   └── CaseDetailPage.jsx
├── components/
│   └── caseLog/
│       ├── CaseCard.jsx
│       ├── CaseCardMenu.jsx
│       ├── CaseStatusPill.jsx
│       ├── SeverityIndicator.jsx
│       ├── CaseFilterTabs.jsx
│       ├── ProgressTracker.jsx
│       ├── Timeline.jsx
│       ├── TimelineEvent.jsx
│       ├── AddNoteForm.jsx
│       ├── DeadlineCard.jsx
│       ├── CaseActionsCard.jsx
│       ├── CaseDocuments.jsx
│       ├── CaseContacts.jsx
│       ├── DeadlineAlertBanner.jsx
│       ├── NewCaseModal.jsx
│       └── ShareCaseModal.jsx
├── context/
│   └── CaseLogContext.jsx
├── data/
│   └── mockCaseLogs.js
└── styles/
    └── caselog.css

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
FINAL REQUIREMENTS — NON-NEGOTIABLE
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

1.  Build ALL components and pages. Zero TODOs.
    Zero placeholder content.

2.  Bengali text: Hind Siliguri.
    All UI labels, numbers, dates: Inter.

3.  All 10 animations must be visible and smooth.

4.  Progress tracker must fill the line between
    completed nodes on mount with lineFill animation.
    Current node must have nodePulse animation.

5.  Timeline events must appear with staggered
    timelineEventIn animation on page load.

6.  Status change dropdown must actually update
    the case status in state AND add a new
    status_changed timeline event immediately.

7.  Note add/edit/delete must work fully in state
    without a backend. Notes save to CaseLogContext.

8.  Deadline card urgency color must change
    dynamically based on days remaining:
    >30 days: normal | 7-30 days: amber |
    <7 days: red | overdue: red + "মেয়াদ শেষ!"

9.  DeadlineAlertBanner must appear at top of
    list page if any case has deadline ≤ 7 days.
    Must be dismissible (disappears for this session).

10. Both list view and cards view must be fully
    functional and toggle smoothly.

11. Filter tabs must filter by case status.
    Search must filter by title + category
    + problem preview (Bengali text safe).

12. Share modal copy button: show "কপি হয়েছে ✓"
    for exactly 2000ms then revert.

13. "Proti-কে জিজ্ঞেস করুন" must set
    localStorage with case context so ChatPage
    can read it and show the pre-filled banner.

14. Design must be pixel-consistent with all
    existing pages — same colors, shadows,
    border-radius, and font sizes throughout.

15. All mock data in mockCaseLogs.js.
    No hardcoded data inside components.
```