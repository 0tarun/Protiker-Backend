Based on everything we have built so far — login, registration, chat page, and dashboard — the next logical frontend feature is **Feature 2: Smart Document Automator**. It connects directly to the chat page (after Proti gives guidance, the user clicks "দলিল তৈরি করুন") and also works standalone from the dashboard.

Here is your complete prompt.

---

```
You are a senior React.js UI/UX engineer. Build the complete
frontend for "Protiker" Feature 2 — Smart Document Automator.
This feature lets users generate legally-formatted Bengali
documents (complaint letters, legal notices, GD drafts) either
from an existing AI chat session or standalone.

Read every section fully before writing any code.
This prompt is fully self-contained and connects to the
existing login, chat, and dashboard pages already built.

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
PROJECT CONTEXT — WHAT IS ALREADY BUILT
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

Already built and must be consistent with:
  /login          → LoginPage.jsx
  /signup         → SignupPage.jsx
  /dashboard      → DashboardPage.jsx + Sidebar.jsx
  /chat           → ChatPage.jsx (AI Legal Guidance)

This feature lives at:
  /documents              → DocumentsPage.jsx
                            (lists all documents)
  /documents/new          → NewDocumentPage.jsx
                            (document type picker)
  /documents/create/:id   → DocumentFormPage.jsx
                            (smart form + preview)
  /documents/:id          → DocumentDetailPage.jsx
                            (view + download)

Navigation: "আমার দলিলপত্র" in the existing Sidebar
already has this route. Make it active on these pages.

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
DESIGN SYSTEM — COPY EXACTLY FROM EXISTING PAGES
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

Colors (identical to login, dashboard, chat pages):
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

Layout (same as dashboard):
  Sidebar : 260px fixed left
  Content : margin-left 260px, padding 32px 40px
  Min-width: 1024px, desktop only

Import and reuse from existing project:
  Sidebar.jsx        (unchanged — already built)
  TopBar.jsx         (adapt title per page)

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
DATABASE REFERENCE (for mock data structure)
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

Tables used by this feature (already designed):

document_templates:
  id, slug, name_bn, name_en, category_id,
  addressed_to, legal_basis, is_mvp,
  supports_bn, supports_en, display_order

template_fields:
  id, template_id, field_key, label_bn, label_en,
  placeholder_bn, field_type, select_options,
  is_required, can_prefill_from_chat, hint_bn,
  display_order

generated_documents:
  id, user_id, template_id, session_id (nullable),
  language, generation_method, doc_status,
  file_path, file_format, share_token,
  share_expires_at, download_count, ai_draft_text

document_field_values:
  id, document_id, field_id, field_key,
  field_value, prefilled_by_ai, was_edited

submission_guides:
  id, template_id, office_name_bn, office_name_en,
  bring_with_you_bn, instructions_bn, has_fee,
  deadline_note_bn, free_aid_available,
  free_aid_contact

MVP templates (build these 3 first):
  1. slug: 'unpaid-salary-notice'
     name: "বকেয়া বেতন দাবি নোটিশ"
     addressed_to: employer
     law: Bangladesh Labour Act 2006, Sec 132

  2. slug: 'illegal-eviction-complaint'
     name: "অবৈধ উচ্ছেদ অভিযোগপত্র"
     addressed_to: magistrate
     law: House Rent Control Act 1991

  3. slug: 'general-diary-draft'
     name: "জিডি আবেদন (থানা)"
     addressed_to: police
     law: Code of Criminal Procedure 1898

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
PAGE 1 — DOCUMENTS LIST PAGE
Route: /documents
File : src/pages/DocumentsPage.jsx
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

Uses existing Sidebar (active: "আমার দলিলপত্র").

TOP BAR:
  Left:
    Page title: "আমার দলিলপত্র"
    Hind Siliguri 24px weight 600 #1C1B1A
    Sub: "আপনার তৈরি সকল আইনি দলিল"
    Hind Siliguri 14px #4A4845

  Right:
    Primary button: "+ নতুন দলিল তৈরি"
      Background: linear-gradient(135deg,#1D9E75,#0F6E56)
      Color: white, border: none, border-radius: 12px
      Padding: 10px 24px
      Font: Hind Siliguri 14px weight 500
      Icon: FilePlus (lucide, 16px) left
      Box-shadow: 0 4px 14px rgba(29,158,117,0.30)
      Hover: deeper gradient, translateY(-1px)
      On click: navigate to /documents/new

STATS BAR (4 mini stat cards in a row, gap 16px):
  Same style as dashboard stats but smaller.
  Height: auto, padding: 16px 20px

  Stat 1: total docs created | "মোট দলিল" | FileText
  Stat 2: downloaded count   | "ডাউনলোড"  | Download
  Stat 3: draft count        | "খসড়া"     | Edit
  Stat 4: submitted count    | "জমা দেওয়া"| CheckCircle

  Icon colors: #1D9E75 | #378ADD | #EF9F27 | #639922

FILTER ROW (below stats, margin-top: 24px):
  Display: flex, align-items: center,
           justify-content: space-between

  Left — filter tabs (pill group):
    Background: white, border-radius: 10px
    Border: 1px solid rgba(0,0,0,0.08)
    Padding: 4px, display: inline-flex, gap: 4px

    Tabs: "সব দলিল" | "খসড়া" | "তৈরি হয়েছে"
          | "ডাউনলোড" | "জমা দেওয়া"

    Active tab:
      Background: #1D9E75, color: white
      Border-radius: 7px, padding: 6px 16px
      Font: Hind Siliguri 13px weight 500

    Inactive tab:
      Background: transparent, color: #4A4845
      Padding: 6px 16px
      Font: Hind Siliguri 13px
      Hover: background #F4F6F8

  Right — search + sort:
    Search input (same style as dashboard TopBar):
      Width: 220px, placeholder: "দলিল খুঁজুন..."

    Sort dropdown:
      Background: white
      Border: 1px solid rgba(0,0,0,0.08)
      Border-radius: 10px
      Padding: 8px 14px
      Font: Hind Siliguri 13px
      Options: "সর্বশেষ" | "পুরনো" | "নাম অনুযায়ী"

DOCUMENT CARDS GRID:
  Display: grid
  Grid-template-columns: repeat(3, 1fr)
  Gap: 20px
  Margin-top: 20px

  Each document card:
    Background   : white
    Border       : 1px solid rgba(0,0,0,0.07)
    Border-radius: 16px
    Padding      : 20px
    Cursor       : pointer
    Transition   : all 200ms ease
    Position     : relative

    Hover:
      Transform  : translateY(-3px)
      Box-shadow : 0 8px 24px rgba(0,0,0,0.09)
      Border-color: rgba(29,158,117,0.20)

  CARD STRUCTURE:

    TOP ROW (flex, space-between, align-start):
      Left: document type icon container
        44px × 44px, border-radius: 12px
        Icon: FileText (lucide, 20px)

      Right: 3-dot menu button (MoreVertical lucide)
        28px × 28px, border-radius: 6px
        Color: #888780
        Hover: background #F4F6F8, color #1C1B1A

        Dropdown menu (on click):
          White card, border-radius: 10px
          Box-shadow: shadow-md
          Padding: 4px
          Position: absolute, top: 52px, right: 20px
          Z-index: 20
          Width: 160px

          Menu items:
            Download (lucide 14px) "ডাউনলোড করুন"
            Eye      (lucide 14px) "দেখুন"
            Share2   (lucide 14px) "শেয়ার করুন"
            Trash2   (lucide 14px) "মুছুন"
              (red color on hover)

          Each item: flex, gap 8px, padding 8px 12px
          Border-radius: 7px, font 13px
          Hover: background #F4F6F8

    DOCUMENT NAME (margin-top: 14px):
      Hind Siliguri 15px weight 600 #1C1B1A
      Line-height: 1.4

    STATUS PILL (margin-top: 8px):
      Inline-flex, border-radius: 100px
      Padding: 3px 10px, font Inter 11px weight 500

      draft:
        Background: #FAEEDA, color: #854F0B
        Text: "খসড়া · Draft"
      generated:
        Background: #E6F1FB, color: #185FA5
        Text: "তৈরি হয়েছে · Generated"
      downloaded:
        Background: #E1F5EE, color: #0F6E56
        Text: "ডাউনলোড · Downloaded"
      submitted:
        Background: #EAF3DE, color: #3B6D11
        Text: "জমা দেওয়া · Submitted"

    META ROW (margin-top: 10px, flex, gap 12px):
      Calendar icon (12px #888780) + date
      Inter 12px #888780

      If generation_method = "chat_linked":
        MessageCircle icon (12px #1D9E75)
        + "চ্যাট থেকে তৈরি"
        Inter 12px #1D9E75

    DIVIDER: 1px rgba(0,0,0,0.06) margin: 14px 0

    BOTTOM ROW (flex, gap 8px):
      Download button:
        Flex: 1
        Background: #E1F5EE
        Border: none, border-radius: 8px
        Padding: 8px
        Color: #0F6E56, font: Inter 12px weight 500
        Icon: Download (lucide, 14px)
        Text: "PDF ডাউনলোড"
        Hover: background #1D9E75, color white

      View button:
        36px × 36px, border-radius: 8px
        Background: white
        Border: 1px solid rgba(0,0,0,0.08)
        Icon: Eye (lucide, 14px, #888780)
        Hover: border-color #1D9E75, icon #1D9E75

  EMPTY STATE (when no documents):
    Centered, padding: 80px 0
    Illustration: large FileX icon (lucide, 64px)
    Color: rgba(0,0,0,0.12)
    Text: "এখনো কোনো দলিল তৈরি হয়নি"
    Hind Siliguri 18px weight 500 #888780
    Sub: "প্রথম দলিল তৈরি করতে উপরের বোতামে ক্লিক করুন"
    14px #888780, margin-top: 8px
    Button: "+ নতুন দলিল তৈরি" (same as top bar)
    Margin-top: 20px

MOCK DOCUMENTS DATA (src/data/mockDocuments.js):

export const mockDocuments = [
  {
    id: "doc-001",
    templateSlug: "unpaid-salary-notice",
    name: "বকেয়া বেতন দাবি নোটিশ",
    status: "downloaded",
    generationMethod: "chat_linked",
    language: "bn",
    format: "pdf",
    createdAt: "2026-06-07T10:30:00",
    downloadCount: 2,
    iconBg: "#E1F5EE",
    iconColor: "#1D9E75"
  },
  {
    id: "doc-002",
    templateSlug: "illegal-eviction-complaint",
    name: "অবৈধ উচ্ছেদ অভিযোগপত্র",
    status: "generated",
    generationMethod: "standalone",
    language: "bn",
    format: "pdf",
    createdAt: "2026-06-06T15:20:00",
    downloadCount: 0,
    iconBg: "#E6F1FB",
    iconColor: "#378ADD"
  },
  {
    id: "doc-003",
    templateSlug: "general-diary-draft",
    name: "জিডি আবেদন (থানা)",
    status: "draft",
    generationMethod: "standalone",
    language: "bn",
    format: "pdf",
    createdAt: "2026-06-04T09:00:00",
    downloadCount: 0,
    iconBg: "#FAEEDA",
    iconColor: "#EF9F27"
  }
]

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
PAGE 2 — NEW DOCUMENT PICKER PAGE
Route: /documents/new
File : src/pages/NewDocumentPage.jsx
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

This page is shown when user clicks
"+ নতুন দলিল তৈরি" from dashboard or documents list.

PAGE HEADER:
  Back button: ChevronLeft (lucide, 20px) + "ফিরে যান"
  Inter 14px #4A4845, cursor pointer
  Hover: color #1D9E75

  Title: "কোন ধরনের দলিল চাই?"
  Hind Siliguri 26px weight 600 #1C1B1A
  Margin-top: 8px

  Subtitle: "সমস্যা অনুযায়ী দলিলের ধরন বেছে নিন"
  Hind Siliguri 14px #4A4845

FROM CHAT BANNER (shown when sessionId exists in
  localStorage or URL param):

  Background   : linear-gradient(135deg,
                   #E1F5EE, #F0FBF7)
  Border       : 1px solid rgba(29,158,117,0.25)
  Border-radius: 14px
  Padding      : 18px 22px
  Margin-top   : 24px
  Display      : flex, align-items: center,
                 gap: 14px

  Left: Sparkles icon (lucide, 22px, #1D9E75)
        in a circle: 40px, background #1D9E75,
        color white, border-radius: 50%

  Middle:
    Title: "চ্যাট থেকে তথ্য স্বয়ংক্রিয়ভাবে পূরণ হবে"
    Hind Siliguri 14px weight 600 #0F6E56
    Sub: "Proti আপনার কথোপকথন থেকে দলিলের তথ্য
          নিজেই ভরে দেবে।"
    Hind Siliguri 13px #1D9E75, margin-top: 4px

  Right:
    "চ্যাটে ফিরুন" link button
    Inter 13px #1D9E75, underline

  ANIMATION on mount:
    @keyframes bannerSlideIn:
      from { opacity: 0; transform: translateX(-12px); }
      to   { opacity: 1; transform: translateX(0); }
    Duration: 300ms ease-out

CATEGORY FILTER (horizontal scroll tabs):
  Margin-top: 28px
  Display: flex, gap: 8px, overflow-x: auto
  Hide scrollbar (scrollbar-width: none)

  "সব ধরন" (default active) + one per category:
  "শ্রম অধিকার" | "বাড়িভাড়া" | "পারিবারিক সহিংসতা"
  | "ভোক্তা অধিকার" | "জমি ও সম্পত্তি"
  | "পুলিশ ও গ্রেফতার"

  Each tab pill:
    Padding: 7px 18px, border-radius: 100px
    Font: Hind Siliguri 13px
    Border: 1px solid rgba(0,0,0,0.10)
    White-space: nowrap

    Active: background #1D9E75, color white,
            border-color: #1D9E75
    Inactive: background white, color #4A4845
    Hover: border-color #1D9E75, color #1D9E75

DOCUMENT TEMPLATE CARDS GRID:
  Display: grid
  Grid-template-columns: repeat(3, 1fr)
  Gap: 18px
  Margin-top: 20px

  Each template card:
    Background   : white
    Border       : 1.5px solid rgba(0,0,0,0.08)
    Border-radius: 16px
    Padding      : 22px
    Cursor       : pointer
    Transition   : all 200ms ease
    Position     : relative

    Hover:
      Border     : 1.5px solid #1D9E75
      Box-shadow : 0 8px 24px rgba(29,158,117,0.12)
      Transform  : translateY(-3px)

    Selected state (one can be selected):
      Border     : 2px solid #1D9E75
      Box-shadow : 0 0 0 4px rgba(29,158,117,0.12)
      Background : #FAFFFE

    MVP BADGE (top-right, position absolute):
      Background: #EAF3DE
      Color: #0F6E56
      Font: Inter 10px weight 600
      Padding: 3px 8px
      Border-radius: 0 14px 0 8px
      Text: "MVP"
      Only shown for first 3 templates

    TOP SECTION:
      Icon container:
        50px × 50px, border-radius: 14px
        Icon: FileText (lucide, 22px)

      Title (margin-top: 14px):
        Hind Siliguri 15px weight 600 #1C1B1A

      Law reference (margin-top: 6px):
        Inter 11px #888780
        Example: "Labour Act 2006 · Sec 132"

      Description (margin-top: 10px):
        Hind Siliguri 13px #4A4845
        Line-height: 1.6

    DIVIDER: 1px rgba(0,0,0,0.06), margin: 14px 0

    BOTTOM SECTION (flex, space-between):
      Addressed to:
        Display: flex, gap: 6px, align-items: center
        Building (lucide, 13px, #888780)
        "বরাবর: employer_name"
        Inter 12px #888780

      Fields count:
        Display: flex, gap: 6px, align-items: center
        ListChecks (lucide, 13px, #888780)
        "১০টি তথ্য প্রয়োজন"
        Inter 12px #888780

MOCK TEMPLATES (src/data/mockTemplates.js):

export const mockTemplates = [
  {
    id: 1,
    slug: "unpaid-salary-notice",
    name_bn: "বকেয়া বেতন দাবি নোটিশ",
    name_en: "Unpaid Salary Demand Notice",
    category: "শ্রম অধিকার",
    addressedTo: "মালিক / নিয়োগকর্তা",
    legalBasis: "Labour Act 2006 · Sec 132",
    description: "মালিক বেতন না দিলে এই নোটিশ পাঠান।",
    fieldCount: 10,
    isMvp: true,
    iconBg: "#E1F5EE",
    iconColor: "#1D9E75"
  },
  {
    id: 2,
    slug: "illegal-eviction-complaint",
    name_bn: "অবৈধ উচ্ছেদ অভিযোগপত্র",
    name_en: "Illegal Eviction Complaint",
    category: "বাড়িভাড়া",
    addressedTo: "নির্বাহী ম্যাজিস্ট্রেট",
    legalBasis: "House Rent Control Act 1991",
    description: "বাড়িওয়ালা জোরপূর্বক উচ্ছেদ করতে চাইলে।",
    fieldCount: 10,
    isMvp: true,
    iconBg: "#E6F1FB",
    iconColor: "#378ADD"
  },
  {
    id: 3,
    slug: "general-diary-draft",
    name_bn: "জিডি আবেদন (থানা)",
    name_en: "General Diary Draft",
    category: "পুলিশ ও গ্রেফতার",
    addressedTo: "ভারপ্রাপ্ত কর্মকর্তা, থানা",
    legalBasis: "CrPC 1898",
    description: "থানায় সাধারণ ডায়েরি করার জন্য।",
    fieldCount: 10,
    isMvp: true,
    iconBg: "#FAEEDA",
    iconColor: "#EF9F27"
  },
  {
    id: 4,
    slug: "wrongful-termination",
    name_bn: "অন্যায় ছাঁটাই অভিযোগপত্র",
    name_en: "Wrongful Termination Complaint",
    category: "শ্রম অধিকার",
    addressedTo: "শ্রম আদালত",
    legalBasis: "Labour Act 2006 · Sec 26",
    description: "বেআইনিভাবে চাকরি থেকে বরখাস্ত হলে।",
    fieldCount: 9,
    isMvp: false,
    iconBg: "#E1F5EE",
    iconColor: "#1D9E75"
  },
  {
    id: 5,
    slug: "domestic-violence-complaint",
    name_bn: "পারিবারিক সহিংসতা অভিযোগপত্র",
    name_en: "Domestic Violence Complaint",
    category: "পারিবারিক সহিংসতা",
    addressedTo: "মহিলা ডেস্ক, পুলিশ",
    legalBasis: "Domestic Violence Act 2010",
    description: "পারিবারিক সহিংসতার শিকার হলে।",
    fieldCount: 8,
    isMvp: false,
    iconBg: "#FCEBEB",
    iconColor: "#E24B4A"
  },
  {
    id: 6,
    slug: "consumer-complaint",
    name_bn: "ভোক্তা অধিকার অভিযোগপত্র",
    name_en: "Consumer Rights Complaint",
    category: "ভোক্তা অধিকার",
    addressedTo: "DNCRP অফিস",
    legalBasis: "Consumer Rights Act 2009",
    description: "পণ্য বা সেবা নিয়ে প্রতারিত হলে।",
    fieldCount: 7,
    isMvp: false,
    iconBg: "#FAEEDA",
    iconColor: "#EF9F27"
  }
]

STICKY BOTTOM BAR (appears after template selected):
  Position: fixed, bottom: 0
  Left: 260px (sidebar width), right: 0
  Background: white
  Border-top: 1px solid rgba(0,0,0,0.08)
  Box-shadow: 0 -4px 20px rgba(0,0,0,0.06)
  Padding: 16px 40px
  Display: flex, align-items: center,
           justify-content: space-between
  Z-index: 50

  Left side:
    Selected document name (Hind Siliguri 15px weight 600)
    + law reference (Inter 12px #888780 below)

  Right side (flex, gap: 12px):
    "বাতিল করুন" button:
      Background: white
      Border: 1px solid rgba(0,0,0,0.10)
      Border-radius: 10px
      Padding: 10px 20px
      Font: Inter 13px #4A4845

    "এই দলিল তৈরি করুন →" button:
      Background: linear-gradient(135deg,#1D9E75,#0F6E56)
      Color: white, border: none
      Border-radius: 10px, padding: 10px 24px
      Font: Hind Siliguri 14px weight 500
      Icon: ArrowRight (lucide, 16px) right
      Box-shadow: 0 4px 14px rgba(29,158,117,0.30)

  ANIMATION on appear:
    @keyframes bottomBarIn:
      from { transform: translateY(100%); opacity: 0; }
      to   { transform: translateY(0); opacity: 1; }
    Duration: 250ms ease-out

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
PAGE 3 — DOCUMENT FORM PAGE (Smart Form + Preview)
Route: /documents/create/:templateSlug
File : src/pages/DocumentFormPage.jsx
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

This is the most important page.
Layout: two-column split (no sidebar on this page)
  Left  : 480px fixed — smart form
  Right : flex 1 — live document preview

LEFT COLUMN — FORM PANEL:
  Background: white
  Height: 100vh, overflow-y: auto
  Border-right: 1px solid rgba(0,0,0,0.08)
  Padding: 32px 32px 120px

  PANEL HEADER:
    Back link: ChevronLeft + "দলিল বেছে নিন"
    Inter 13px #888780, margin-bottom: 24px

    Document type badge:
      Background: #E1F5EE, color: #0F6E56
      Border-radius: 100px, padding: 4px 14px
      Font: Inter 12px weight 500
      Icon: FileText (lucide, 12px)

    Title: template.name_bn
      Hind Siliguri 20px weight 600 #1C1B1A
      Margin-top: 10px

    Law reference:
      Inter 12px #888780, margin-top: 4px

    PROGRESS BAR (margin-top: 16px):
      Label row (flex space-between):
        Left: "ধাপ {current} / {total}"
              Inter 12px #888780
        Right: "{percent}% সম্পন্ন"
               Inter 12px #1D9E75

      Bar track:
        Height: 6px, background: #F0F2F5
        Border-radius: 100px, margin-top: 6px

      Bar fill:
        Height: 100%, background: #1D9E75
        Border-radius: 100px
        Width: {percent}%
        Transition: width 300ms ease

  AI PREFILL NOTICE (shown if chat_linked):
    Background: #E1F5EE
    Border: 1px solid rgba(29,158,117,0.20)
    Border-radius: 10px
    Padding: 10px 14px
    Margin-bottom: 20px
    Display: flex, gap: 10px, align-items: center
    Icon: Sparkles (lucide, 16px, #1D9E75)
    Text: "Proti আপনার চ্যাট থেকে কিছু তথ্য
           স্বয়ংক্রিয়ভাবে পূরণ করেছে।"
    Hind Siliguri 13px #0F6E56

  FORM FIELDS (dynamic, from template_fields):

    Fields are divided into STEPS (groups of 3-4
    related fields per step). Show one step at a time
    with Next/Prev navigation at the bottom.

    Steps for unpaid-salary-notice:
      Step 1 "আবেদনকারীর তথ্য":
        applicant_name, applicant_address,
        applicant_phone
      Step 2 "মালিকের তথ্য":
        employer_name, employer_address
      Step 3 "বেতন সংক্রান্ত তথ্য":
        unpaid_months, monthly_salary,
        employment_start_date
      Step 4 "নোটিশের বিবরণ":
        last_paid_date, notice_date

    Each field renders based on field_type:

    type = "text" or "phone":
      Standard input (same style as auth pages)
      Height: 48px
      Left icon per field type

    type = "textarea":
      Min-height: 100px
      Resize: vertical, max-height: 200px
      Same border/focus styles

    type = "date":
      Date input, styled to match others
      Right icon: Calendar (lucide)

    type = "number":
      Number input
      Right: Bengali currency "৳" for salary fields

    type = "address":
      Textarea, min-height: 80px

    type = "select":
      Styled select (same as signup division)

    AI PREFILLED FIELD STYLE:
      If prefilled_by_ai = true AND value not empty:
        Input border: 1.5px solid #5DCAA5 (lighter green)
        Background: #F0FBF7
        Right element: small badge "AI" instead of icon
          Background: #1D9E75, color white
          Font: Inter 10px weight 600
          Border-radius: 4px, padding: 2px 5px
        Below field hint:
          "চ্যাট থেকে স্বয়ংক্রিয়ভাবে নেওয়া হয়েছে"
          Inter 11px #1D9E75

      User can edit prefilled values.
      When edited: border goes back to normal focus state
      Track: was_edited = true in state

    FIELD LABEL:
      Hind Siliguri 13px weight 500 #4A4845
      Required star: #E24B4A
      Margin-bottom: 6px

    FIELD HINT (below input, if hint_bn exists):
      Hind Siliguri 12px #888780, margin-top: 4px

    FIELD ERROR (on blur validation):
      Same style as auth pages
      AlertCircle icon + Bengali error text

  STEP NAVIGATION (fixed bottom of form panel):
    Position: sticky, bottom: 0
    Background: white
    Border-top: 1px solid rgba(0,0,0,0.08)
    Padding: 16px 32px
    Display: flex, justify-content: space-between

    Prev button (if not first step):
      Background: white
      Border: 1px solid rgba(0,0,0,0.10)
      Border-radius: 10px, padding: 10px 20px
      Icon: ChevronLeft (lucide, 16px) left
      Text: "আগের ধাপ"
      Font: Inter 13px #4A4845

    Next button (if not last step):
      Background: #1D9E75, color white
      Border-radius: 10px, padding: 10px 24px
      Text: "পরের ধাপ"
      Icon: ChevronRight (lucide, 16px) right
      Font: Inter 13px weight 500
      Hover: #0F6E56

    Generate button (on last step):
      Background: linear-gradient(135deg,#1D9E75,#0F6E56)
      Color: white, border: none
      Border-radius: 10px, padding: 12px 28px
      Font: Hind Siliguri 15px weight 600
      Icon: FileCheck (lucide, 18px) left
      Text: "দলিল তৈরি করুন"
      Box-shadow: 0 4px 14px rgba(29,158,117,0.30)

      Loading state:
        Spinner animation, text: "তৈরি হচ্ছে..."
        Simulate 2000ms delay

RIGHT COLUMN — LIVE PREVIEW PANEL:
  Background: #F4F6F8
  Height: 100vh, overflow-y: auto
  Padding: 32px

  PANEL HEADER:
    "দলিলের পূর্বরূপ"
    Inter 14px weight 500 #888780
    Flex row with language toggle right:
      "বাংলা | English" pill toggle
      Same style as auth LanguageToggle component

  DOCUMENT PREVIEW CARD:
    Background: white
    Border-radius: 12px
    Box-shadow: shadow-md
    Padding: 40px
    Min-height: 600px
    Font-family: 'Hind Siliguri'
    Position: relative

    DOCUMENT HEADER:
      Center aligned

      Organization line:
        "গণপ্রজাতন্ত্রী বাংলাদেশ সরকার"
        (if addressed_to = government office)
        OR blank
        Inter 11px #888780

      Document title (large):
        Hind Siliguri 18px weight 600 #1C1B1A
        Border-bottom: 2px solid #1D9E75
        Padding-bottom: 8px, margin-bottom: 16px

      Reference + date row:
        Reference: "বিষয়: {document subject}"
        Date: current date in Bengali format
        Font: Hind Siliguri 13px #4A4845

    DOCUMENT BODY:
      The preview renders the actual Bengali legal
      text of the document, with user-filled values
      highlighted in green.

      Highlighted value spans:
        Background: rgba(29,158,117,0.10)
        Color: #0F6E56
        Border-radius: 3px
        Padding: 0 3px

      Empty field placeholders (not yet filled):
        Background: #FAEEDA
        Color: #854F0B
        Border-radius: 3px
        Border-bottom: 1px dashed #EF9F27
        Padding: 0 3px
        Text: "______" or field label

      Hind Siliguri 14px #1C1B1A, line-height: 1.85

    DOCUMENT TEMPLATE TEXT (for each MVP template):

    For unpaid-salary-notice:
    "বরাবর,
     {employer_name} সাহেব/মহোদয়,
     {employer_address}

     বিষয়: বকেয়া মজুরি পরিশোধের দাবিতে নোটিশ।

     জনাব,
     আমি {applicant_name}, আপনার প্রতিষ্ঠানে
     {employment_start_date} তারিখ থেকে কর্মরত আছি।
     আপনি বাংলাদেশ শ্রম আইন ২০০৬ এর ধারা ১৩২
     লঙ্ঘন করে বিগত {unpaid_months} মাস যাবৎ আমার
     প্রাপ্য মাসিক মজুরি {monthly_salary} টাকা
     পরিশোধ করেননি।

     অতএব, এই নোটিশ প্রাপ্তির ০৭ (সাত) কার্যদিবসের
     মধ্যে সম্পূর্ণ বকেয়া মজুরি ও ক্ষতিপূরণ প্রদান
     করার জন্য অনুরোধ করা হলো। অন্যথায় আইনানুগ
     ব্যবস্থা নিতে বাধ্য হবো।

                              বিনীত,
                              {applicant_name}
                              {applicant_address}
                              মোবাইল: {applicant_phone}
                              তারিখ: {notice_date}"

    For illegal-eviction-complaint:
    Similar structure with relevant fields.

    For general-diary-draft:
    Similar structure with relevant fields.

    SUBMISSION GUIDE (below document body):
      Divider: 1px dashed rgba(0,0,0,0.12), margin: 28px 0

      Section title: "জমা দেওয়ার নির্দেশনা"
        Flex row: Compass (lucide, 16px, #378ADD) + text
        Inter 13px weight 600 #185FA5

      Guide box:
        Background: #E6F1FB
        Border: 1px solid rgba(55,138,221,0.20)
        Border-radius: 10px, padding: 16px

        Office row:
          Building2 (lucide, 14px, #378ADD)
          "কোথায় যাবেন:" Inter 12px weight 500
          Office name: Hind Siliguri 13px #1C1B1A

        Bring items:
          CheckCircle (lucide, 12px, #1D9E75)
          "সাথে নিন:" + bulleted list
          Hind Siliguri 13px #1C1B1A

        Deadline:
          Clock (lucide, 14px, #EF9F27)
          Deadline text in amber color

        Free aid:
          Phone (lucide, 14px, #1D9E75)
          NLASO: 16699

  AFTER DOCUMENT GENERATED (doc_status = "generated"):

    Replace Generate button with download actions.
    Show success state in preview header:

    Success toast (top of preview panel):
      Background: #E1F5EE
      Border: 1px solid rgba(29,158,117,0.25)
      Border-radius: 10px, padding: 12px 16px
      Flex row: CheckCircle icon + text
      "দলিল সফলভাবে তৈরি হয়েছে!"
      Hind Siliguri 14px weight 500 #0F6E56
      ANIMATION: slideDown 300ms ease-out

    Download action buttons (below preview card):
      Row, gap: 12px

      PDF download:
        Background: #1D9E75, color white
        Border-radius: 12px, padding: 12px 24px
        Font: Hind Siliguri 14px weight 500
        Icon: Download (lucide) + "PDF ডাউনলোড"
        Full width

      DOCX download:
        Background: white
        Border: 1.5px solid rgba(0,0,0,0.10)
        Border-radius: 12px, padding: 12px 24px
        Font: Hind Siliguri 14px
        Icon: FileText + "DOCX ডাউনলোড"
        Full width

      Share link row:
        Background: #F8F9FA
        Border: 1px solid rgba(0,0,0,0.08)
        Border-radius: 10px, padding: 10px 14px
        Display: flex, gap: 8px, align-items: center

        Share icon (Share2 lucide, 14px, #888780)
        Link text: "protiker.app/doc/share/a7f3k2..."
          Inter 12px #888780, flex: 1
          Overflow: hidden, text-overflow: ellipsis

        "কপি করুন" button:
          Inter 12px weight 500 #1D9E75
          Cursor: pointer, hover: underline
          On click: copy to clipboard, change to
          "কপি হয়েছে ✓" for 2000ms

      Save to case log:
        Background: white
        Border: 1px solid rgba(0,0,0,0.08)
        Border-radius: 10px, padding: 10px
        Text: "কেস লগে সেভ করুন"
        Hind Siliguri 14px #4A4845
        Icon: BookOpen (lucide, 16px)
        Display: flex, centered, gap: 8px
        Hover: background #E1F5EE, color #0F6E56

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
PAGE 4 — DOCUMENT DETAIL PAGE
Route: /documents/:id
File : src/pages/DocumentDetailPage.jsx
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

Uses existing Sidebar.
Shows the final generated document with all actions.

Layout: two-column (same as form page but static)
  Left: 420px — document info + metadata
  Right: flex 1 — document preview (read-only)

LEFT PANEL — DOCUMENT INFO:
  Background: white, height: 100vh, overflow-y: auto
  Border-right: 1px solid rgba(0,0,0,0.08)
  Padding: 32px

  Back: ChevronLeft + "দলিলের তালিকা"

  Document icon (56px, centered):
    Icon bg color per template
    Icon: FileText (lucide, 26px)
    Border-radius: 16px

  Document name:
    Hind Siliguri 20px weight 600 #1C1B1A
    Text-align: center, margin-top: 14px

  Status pill (centered):
    Same status pill styles from list page

  META CARDS (2×2 grid, gap 12px, margin-top 20px):
    Each: background #F8F9FA, border-radius 10px,
          padding 12px, border 1px solid rgba(0,0,0,0.07)

    Top-left : Calendar icon | "তৈরির তারিখ" | date
    Top-right: Download icon  | "ডাউনলোড"    | count
    Bot-left : Globe icon     | "ভাষা"        | "বাংলা"
    Bot-right: FileType icon  | "ফরম্যাট"    | "PDF"

    Label: Inter 11px #888780
    Value: Hind Siliguri 14px weight 500 #1C1B1A

  If generation_method = "chat_linked":
    Link to source chat:
      Background: #E1F5EE, border-radius: 10px
      Padding: 12px 16px, margin-top: 16px
      Display: flex, gap: 10px, align-items: center
      MessageCircle icon (16px, #1D9E75)
      "উৎস চ্যাট দেখুন →"
      Hind Siliguri 13px #0F6E56, cursor pointer

  FIELD VALUES SUMMARY:
    Section title: "পূরণকৃত তথ্য"
    Inter 12px weight 500 #888780 uppercase

    Each filled field:
      Padding: 10px 0
      Border-bottom: 1px solid rgba(0,0,0,0.06)
      Label: Inter 11px #888780
      Value: Hind Siliguri 13px #1C1B1A

      If prefilled_by_ai:
        Small "AI" tag beside label
        Background: #E1F5EE, color: #0F6E56
        Font: Inter 9px, border-radius: 3px
        Padding: 1px 4px

  ACTION BUTTONS (bottom of left panel, sticky):
    PDF: primary green button (full width)
    DOCX: secondary border button (full width)
    Delete: text button, red, margin-top 8px
      "দলিল মুছুন" Hind Siliguri 13px #E24B4A
      Hover: underline

RIGHT PANEL — READ-ONLY PREVIEW:
  Background: #F4F6F8, overflow-y: auto
  Padding: 32px

  Same document preview card as form page
  (but read-only, no empty placeholders,
   all values shown as green highlights)

  Print button (top-right of preview):
    Printer (lucide, 16px) + "প্রিন্ট করুন"
    Background: white, border: 1px solid rgba(0,0,0,0.08)
    Border-radius: 8px, padding: 7px 14px
    Font: Inter 12px #4A4845

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
STATE MANAGEMENT
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

No Redux. useState + useContext only.

DocumentContext (src/context/DocumentContext.jsx):

State shape:
{
  documents: Document[],
  selectedTemplate: Template | null,
  currentDocument: {
    templateSlug: string,
    sessionId: string | null,
    language: "bn" | "en",
    generationMethod: string,
    fieldValues: {
      [fieldKey]: {
        value: string,
        prefilledByAi: boolean,
        wasEdited: boolean
      }
    },
    currentStep: number,
    totalSteps: number,
    docStatus: "draft"|"generated"|"downloaded",
    aiDraftText: string | null,
    shareToken: string | null
  } | null,
  isGenerating: boolean,
  activeFilter: string
}

Actions:
  SELECT_TEMPLATE
  SET_FIELD_VALUE
  NEXT_STEP
  PREV_STEP
  SET_GENERATING
  DOCUMENT_GENERATED
  CLEAR_DOCUMENT
  SET_FILTER

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
CHAT → DOCUMENT BRIDGE
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

On the existing ChatPage.jsx, the "দলিল তৈরি করুন"
button in StructuredResponse.jsx must:

1. Save sessionId to localStorage:
   localStorage.setItem('protiker_doc_session',
   JSON.stringify({
     sessionId: currentSessionId,
     suggestedTemplate: "unpaid-salary-notice",
     prefillData: {
       applicant_name: "রফিকুল ইসলাম",
       employer_name: "ABC Garments",
       unpaid_months: "৩",
       applicant_phone: "01711234567"
     }
   }))

2. Navigate to /documents/new

On NewDocumentPage.jsx mount:
  Read localStorage 'protiker_doc_session'
  If exists: show "from chat" banner
             pre-select the suggested template
             scroll to that template card

On DocumentFormPage.jsx mount:
  Read the same localStorage value
  If exists: pre-fill fields where
             can_prefill_from_chat = true
             with values from prefillData
             Mark those fields as prefilled_by_ai

After document is generated:
  Clear 'protiker_doc_session' from localStorage

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
MOCK DOCUMENT GENERATION (no backend yet)
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

In src/services/mockDocument.js:

export const mockGenerateDocument = async (data) => {
  await new Promise(r => setTimeout(r, 2000))
  return {
    success: true,
    documentId: "doc-" + Date.now(),
    shareToken: "share-" + Math.random()
      .toString(36).slice(2, 9),
    shareExpiresAt: new Date(
      Date.now() + 7*24*60*60*1000
    ).toISOString(),
    aiDraftText: buildDraftText(data),
    docStatus: "generated"
  }
}

const buildDraftText = (data) => {
  const fields = data.fieldValues
  if (data.templateSlug === "unpaid-salary-notice") {
    return `বরাবর,
${fields.employer_name?.value || "______"} সাহেব,
${fields.employer_address?.value || "______"}

বিষয়: বকেয়া মজুরি পরিশোধের দাবিতে নোটিশ।

জনাব,
আমি ${fields.applicant_name?.value || "______"},
আপনার প্রতিষ্ঠানে কর্মরত আছি। আপনি বাংলাদেশ
শ্রম আইন ২০০৬ এর ধারা ১৩২ লঙ্ঘন করে বিগত
${fields.unpaid_months?.value || "______"} মাস যাবৎ
আমার মাসিক মজুরি পরিশোধ করেননি।

অতএব, এই নোটিশ প্রাপ্তির ০৭ কার্যদিবসের মধ্যে
বকেয়া মজুরি পরিশোধের দাবি জানাচ্ছি।

                        বিনীত,
                        ${fields.applicant_name?.value}
                        ${fields.applicant_phone?.value}
                        তারিখ: ${fields.notice_date?.value}`
  }
  return "দলিলের বিষয়বস্তু তৈরি হচ্ছে..."
}

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
ALL ANIMATIONS — COMPLETE LIST
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

All in documents.css. CSS keyframes only.
No libraries.

1. cardIn         — doc cards appear (staggered 80ms)
2. bannerSlideIn  — chat banner slides in from left
3. bottomBarIn    — template sticky bar rises up
4. stepTransition — form step slides left/right
   @keyframes stepForward:
     from { opacity: 0; transform: translateX(20px); }
     to   { opacity: 1; transform: translateX(0); }
   @keyframes stepBack:
     from { opacity: 0; transform: translateX(-20px); }
     to   { opacity: 1; transform: translateX(0); }
   Duration: 200ms ease-out

5. previewUpdate — preview re-renders when field typed
   @keyframes previewFlash:
     0%   { background: rgba(29,158,117,0.08); }
     100% { background: transparent; }
   Duration: 600ms ease-out
   Apply to the changed value span

6. generateLoading — spinner on generate button
   @keyframes spin: 0.7s linear infinite

7. successToast — success banner slides down
   @keyframes slideDown:
     from { opacity: 0; transform: translateY(-12px); }
     to   { opacity: 1; transform: translateY(0); }
   Duration: 300ms ease-out

8. fieldPrefill — AI prefilled field highlight
   @keyframes prefillPop:
     0%   { background: rgba(29,158,117,0.20); }
     100% { background: rgba(29,158,117,0.08); }
   Duration: 800ms ease-out
   Trigger when field is first prefilled

9. progressFill — progress bar fills on step change
   Width transition: 300ms ease

10. copySuccess — "কপি হয়েছে ✓" flash
    Color transition: #1D9E75 for 2s then back

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
FILE STRUCTURE
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

src/
├── pages/
│   ├── DocumentsPage.jsx
│   ├── NewDocumentPage.jsx
│   ├── DocumentFormPage.jsx
│   └── DocumentDetailPage.jsx
├── components/
│   └── documents/
│       ├── DocumentCard.jsx
│       ├── DocumentCardMenu.jsx
│       ├── TemplateCard.jsx
│       ├── CategoryFilter.jsx
│       ├── SmartForm.jsx
│       ├── FormField.jsx
│       ├── StepNavigation.jsx
│       ├── DocumentPreview.jsx
│       ├── SubmissionGuide.jsx
│       ├── DownloadActions.jsx
│       ├── ShareLink.jsx
│       ├── FromChatBanner.jsx
│       └── DocumentEmptyState.jsx
├── context/
│   └── DocumentContext.jsx
├── data/
│   ├── mockDocuments.js
│   ├── mockTemplates.js
│   └── mockFields.js
├── services/
│   └── mockDocument.js
└── styles/
    └── documents.css

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
FINAL REQUIREMENTS — NON-NEGOTIABLE
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

1.  Build ALL 4 pages and ALL components. Zero TODOs.

2.  Bengali text: Hind Siliguri.
    UI labels, numbers, dates, tags: Inter.

3.  All 10 animations must be visible.

4.  Live preview updates in real time as user
    types in any form field. No submit needed.
    Use debounce of 300ms on field changes.

5.  Step navigation must animate (slide left/right)
    when moving between form steps.

6.  Chat → Document bridge must work:
    Set localStorage on chat page,
    read it on document pages,
    pre-fill fields, show banner.

7.  Mock generation: 2 second loading spinner,
    then success state with download buttons.

8.  Copy share link must show "কপি হয়েছে ✓"
    for exactly 2000ms then revert.

9.  3-dot card menu must close when clicking
    anywhere outside it (click outside handler).

10. Filter tabs must actually filter the
    document cards by status.

11. Search input must filter cards by name
    in real time (case-insensitive Bengali).

12. Design must be pixel-consistent with
    dashboard and auth pages. Same exact
    colors, shadows, radii, font sizes.

13. DocumentFormPage has NO sidebar —
    it uses its own two-column layout
    (form left, preview right) full viewport.

14. All other pages use the existing Sidebar
    with "আমার দলিলপত্র" as active nav item.

15. All mock data in /data/ files.
    No hardcoded data inside components.
```