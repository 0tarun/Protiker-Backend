# Implementation Plan - Frontend Contribution & Moderation Dashboard

Create and integrate the frontend user interfaces for writing, submitting, and moderating Rights Library (অধিকার লাইব্রেরি) articles in the Protiker React application. Also, connect the library pages to the real backend APIs instead of mock data.

## User Review Required

> [!IMPORTANT]
> - **Direct Access Buttons**: Instead of building a complex separate admin dashboard, we will place **role-based action buttons** directly on the Rights Library landing page (`/library`).
> - **Student / Contributor Button**: If the logged-in user's role is `LAW_STUDENT`, `NGO_WORKER`, or `RESEARCHER`, a **"নতুন আর্টিকেল লিখুন" (Write New Article)** button will appear, linking to `/library/submit`.
> - **Researcher / Reviewer Button**: If the logged-in user's role is `RESEARCHER`, a **"মডারেশন প্যানেল" (Moderation Panel)** button will appear, linking to `/library/moderation`.
> - This keeps the UI clean and integrates moderation directly into the library home page for authorized users.

## Proposed Changes

---

### Frontend Components

#### [NEW] [libraryService.js](file:///C:/app/Protiker/Frontend/src/services/libraryService.js)
Axios-based service to communicate with all backend library endpoints:
- `getCategories()`: fetches categories.
- `getArticlesByCategory(slug)`: fetches articles of a category.
- `getArticleDetail(categorySlug, articleSlug)`: fetches full article detail.
- `getMostRead()`: fetches top read articles.
- `getRecent()`: fetches recently published articles.
- `search(query)`: searches articles & categories.
- `vote(id, helpful)`: votes on helpfulness.
- `submitArticle(payload)`: submits draft article.
- `getMySubmissions()`: fetches user submissions.
- `getPendingArticles()`: fetches pending queue.
- `reviewArticle(id, payload)`: approves/rejects article.

#### [NEW] [LibrarySubmitPage.jsx](file:///C:/app/Protiker/Frontend/src/pages/LibrarySubmitPage.jsx)
Page for student article writing & tracking:
- Form to write article metadata (title, category, tags, read time, difficulty).
- Dynamic section-creator to add multiple rich content sections (Paragraphs, checklists, steps, laws cited).
- Submission history panel listing the user's previous articles, showing status badges (`APPROVED`, `PENDING_REVIEW`, `REJECTED`) and showing the rejection reason in a tooltip if rejected.

#### [NEW] [LibraryModerationPage.jsx](file:///C:/app/Protiker/Frontend/src/pages/LibraryModerationPage.jsx)
Dashboard for article reviewers (`RESEARCHER` role):
- Lists all articles with status `PENDING_REVIEW`.
- In-page previewer showing the details of the selected submission.
- **Approve Action**: Hits review endpoint with `approve: true` (which triggers RAG vector indexing on backend).
- **Reject Action**: Triggers a modal to input a rejection reason, then hits review endpoint with `approve: false`.

#### [MODIFY] [App.jsx](file:///C:/app/Protiker/Frontend/src/App.jsx)
- Register routes:
  - `/library/submit` -> `<ProtectedRoute><LibrarySubmitPage /></ProtectedRoute>`
  - `/library/moderation` -> `<ProtectedRoute><LibraryModerationPage /></ProtectedRoute>`

#### [MODIFY] [Sidebar.jsx](file:///C:/app/Protiker/Frontend/src/components/dashboard/Sidebar.jsx) or [LeftPanel.jsx](file:///C:/app/Protiker/Frontend/src/components/layout/LeftPanel.jsx)
- Inspect sidebar/layout files to add links to the submission page and moderation panel conditionally based on user role (`LAW_STUDENT`, `RESEARCHER`).

#### [MODIFY] [LibraryHomePage.jsx](file:///C:/app/Protiker/Frontend/src/pages/LibraryHomePage.jsx), [CategoryPage.jsx](file:///C:/app/Protiker/Frontend/src/pages/CategoryPage.jsx), [ArticlePage.jsx](file:///C:/app/Protiker/Frontend/src/pages/ArticlePage.jsx)
- Update state hooks to fetch data from `libraryService.js` on mount.
- Keep the existing premium aesthetics, CSS variables, and layout styles intact.

---

## Verification Plan

### Automated Tests
- Build and run the Vite React app compiler to ensure no JSX/JS compilation or lint errors.
- Verify through building.

### Manual Verification
1. Login as `LAW_STUDENT` user. Navigate to `/library/submit`.
2. Write and submit a draft article. Verify it appears in "My Submissions" under `PENDING_REVIEW` status.
3. Login as `RESEARCHER` user. Navigate to `/library/moderation`.
4. Select the student's article, review it, and click Approve.
5. Verify it now appears on the public `/library` page and is searchable.
