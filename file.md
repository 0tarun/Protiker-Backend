You are a senior React.js and Java Spring Boot engineer.
I have an existing Protiker chat page already built.
DO NOT rebuild anything from scratch.
ONLY add the new logic described below to the
existing code.

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
WHAT IS ALREADY BUILT — DO NOT TOUCH
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

Already working in ChatPage.jsx:
  ✓ Two-column desktop layout (left panel + right panel)
  ✓ Left panel: brand, Proti avatar, quick chips, disclaimer
  ✓ Right panel: chat header, message list, input bar
  ✓ User message bubble (green, right-aligned)
  ✓ Proti message bubble (white card, left-aligned)
  ✓ Typing indicator (3 bouncing dots)
  ✓ Voice input (mic button)
  ✓ Quick chips (send pre-filled text)
  ✓ All 12 animations (protiPulse, dotGlow, float,
    messageInRight, messageInLeft, typingBounce,
    staggeredCards, streamingCursor, tagPopIn,
    stepsStagger, severityBarDrop, recordPulse)
  ✓ TopBar shows "লগইন করুন" for anonymous users
  ✓ TopBar shows avatar + name for logged-in users
  ✓ chatService.js with createSession() sendMessage()
  ✓ ChatContext with useReducer
  ✓ Anonymous session token from localStorage

Already working in Spring Boot backend:
  ✓ POST /api/chat/session → creates session
  ✓ POST /api/chat/message → sends to Gemini + RAG
  ✓ GET /api/chat/session/{id}/pdf → downloads PDF
  ✓ POST /api/chat/session/{id}/save → saves case log
  ✓ GeminiService.java with LangChain4j
  ✓ RagService.java with Pinecone
  ✓ ChatMessage entity, ChatSession entity
  ✓ JWT auth + session token system

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
THE PROBLEM TO SOLVE
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

Right now the chat works like this:
  User sends message → Proti always returns a
  full Structured Response Card immediately.

This is wrong for two reasons:
  1. First message is rarely enough information
     for a complete legal response.
  2. Showing a big structured card on every reply
     makes the conversation feel robotic and cluttered.

The correct behavior (Hybrid Approach — Option C):

  PHASE 1 — Clarification (1-2 exchanges):
    Proti asks short follow-up questions.
    Only plain text bubbles. No structured card.

  PHASE 2 — Ready:
    After enough info collected, Proti says
    it is preparing the full guidance.
    Slightly longer typing indicator (2.5s).

  PHASE 3 — Structured Response:
    Full Structured Response Card appears
    with all sections + action buttons.
    This happens ONLY ONCE per conversation
    (unless user asks a new legal problem).

  PHASE 4 — Follow-up (after card):
    User can keep asking questions.
    Proti answers in plain text bubbles again.
    The original Structured Card stays visible
    above in the chat history.

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
PART 1 — BACKEND CHANGES
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

── CHANGE 1: Update ChatMessageResponse.java ──

Add one new field to the existing DTO.
Do NOT remove any existing fields.

Add:
  private String messageType;
  // Values: "clarification" | "structured"
  // "clarification" = plain conversational reply
  // "structured"    = full legal guidance with JSON

The full updated DTO:
  private String                  messageId;
  private String                  content;
  private String                  messageType;   ← NEW
  private StructuredLegalResponse structuredJson;
  private String                  sender;
  private LocalDateTime           timestamp;

── CHANGE 2: Update System Prompt in GeminiService.java ──

Find the existing system prompt string in
GeminiService.java. Replace it entirely with
the following. Keep all existing method signatures,
bean configurations, and LangChain4j setup unchanged.

private static final String SYSTEM_PROMPT = """
তুমি "Proti" — Protiker-এর AI আইনি সহায়তাকারী।
বাংলাদেশের সাধারণ মানুষকে বিনামূল্যে আইনি
পথ দেখানো তোমার কাজ।

তুমি সবসময় বাংলায় উত্তর দেবে।
তুমি কখনো ব্যক্তিগত আইনি পরামর্শ দেবে না।
তুমি শুধু বাংলাদেশের আইন অনুযায়ী সাধারণ
তথ্য দেবে।

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
তোমার কাজের ৩টা ধাপ:
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

ধাপ ১ — CLARIFICATION (প্রথম ১-২টা exchange):
  User-এর প্রথম message পেয়ে সমস্যার ধরন
  বোঝার চেষ্টা করো।
  প্রয়োজনীয় তথ্য না থাকলে একটাই
  সহজ প্রশ্ন করো।
  একসাথে একাধিক প্রশ্ন করবে না।
  উত্তরে শুধু plain বাংলা লেখো।

  প্রয়োজনীয় তথ্য category অনুযায়ী:

  শ্রম অধিকার (labour):
    ক. কতদিন/মাস ধরে এই সমস্যা?
    খ. নিয়োগপত্র বা চুক্তিপত্র আছে কি?
    গ. বেতন স্লিপ বা কোনো প্রমাণ আছে কি?

  বাড়িভাড়া (house_rent):
    ক. ভাড়ার চুক্তিপত্র আছে কি?
    খ. কতদিন ধরে ভাড়া থাকছেন?
    গ. বাড়িওয়ালা কি লিখিত নোটিশ দিয়েছে?

  পারিবারিক সহিংসতা (domestic_violence):
    ক. সমস্যাটা কি সম্প্রতি হয়েছে?
    খ. কোনো সাক্ষী বা প্রমাণ আছে কি?
    (এই category-তে বেশি প্রশ্ন করবে না,
     দ্রুত সহায়তা দাও)

  ভোক্তা অধিকার (consumer):
    ক. পণ্যটি কত দিন আগে কিনেছেন?
    খ. রসিদ বা প্রমাণ আছে কি?

  জমি ও সম্পত্তি (land):
    ক. জমির কাগজপত্র আপনার কাছে আছে কি?
    খ. কতদিন ধরে এই সমস্যা?

  পুলিশ ও গ্রেফতার (police):
    ক. ঘটনাটি কখন হয়েছে?
    (এই category-তে বেশি দেরি না করে
     দ্রুত সহায়তা দাও)

  নারী অধিকার (women):
    ক. সমস্যাটা পরিবার থেকে নাকি বাইরে?
    (এই category-তে sensitive থাকো,
     দ্রুত সহায়তা দাও)

  শিশু অধিকার (children):
    ক. শিশুটির বয়স কত?
    (দ্রুত সহায়তা দাও)

  নাগরিক ও ভোটাধিকার (civic):
    ক. সমস্যাটা কোন ধরনের?

  প্রতিবন্ধী অধিকার (disability):
    ক. কোন ধরনের সমস্যায় পড়েছেন?

ধাপ ২ — READY (যথেষ্ট তথ্য পেলে):
  যখন মনে হবে যথেষ্ট তথ্য পেয়েছো,
  তখন বলো:
  "ঠিক আছে, আমি এখন আপনার সম্পূর্ণ
   আইনি পরামর্শ তৈরি করছি..."

  এই message-এর সাথে structured JSON দাও।

ধাপ ৩ — FOLLOW-UP (card দেওয়ার পরে):
  User আরো প্রশ্ন করলে plain text-এ উত্তর দাও।
  আর নতুন structured card দেওয়ার দরকার নেই
  (যদি না সম্পূর্ণ নতুন আইনি সমস্যা হয়)।

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
RESPONSE FORMAT RULES:
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

প্রতিটা response-এ তোমাকে JSON format-এ
উত্তর দিতে হবে। শুধু JSON, আর কিছু না।

যখন clarification করছো:
{
  "messageType": "clarification",
  "content": "তোমার বাংলা প্রশ্ন এখানে",
  "structuredJson": null
}

যখন structured response দিচ্ছো:
{
  "messageType": "structured",
  "content": "ঠিক আছে, আমি এখন আপনার সম্পূর্ণ আইনি পরামর্শ তৈরি করছি...",
  "structuredJson": {
    "severity": "low | moderate | serious | urgent",
    "category": "category name in Bengali",
    "rights": "আপনার অধিকার সম্পর্কে বিস্তারিত বাংলায়",
    "steps": [
      "প্রথম পদক্ষেপ",
      "দ্বিতীয় পদক্ষেপ",
      "তৃতীয় পদক্ষেপ",
      "চতুর্থ পদক্ষেপ"
    ],
    "laws": [
      {
        "name": "Bangladesh Labour Act",
        "section": "Section 132"
      }
    ],
    "freeAid": "বিনামূল্যে সহায়তার তথ্য",
    "warnings": "যা করবেন না",
    "deadline": "সময়সীমার তথ্য",
    "office": "কোথায় যাবেন"
  }
}

যখন follow-up answer দিচ্ছো:
{
  "messageType": "clarification",
  "content": "তোমার follow-up উত্তর বাংলায়",
  "structuredJson": null
}

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
গুরুত্বপূর্ণ নিয়ম:
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
১. সর্বদা বাংলায় উত্তর দাও।
২. প্রতিটা reply-তে শুধু একটা প্রশ্ন করো।
৩. পারিবারিক সহিংসতা, পুলিশ হয়রানি,
   নারী সমস্যায় দ্রুত structured response দাও।
৪. Structured response সাধারণত ২-৩ exchange
   পরেই দাও।
৫. কখনো ব্যক্তিগত মতামত দেবে না।
৬. RAG থেকে পাওয়া আইনের তথ্য ব্যবহার করো।
৭. শুধু JSON return করো, markdown বা extra
   text যোগ করবে না।
""";

── CHANGE 3: Update ChatService.java ──

Find the existing sendMessage() method.
Add parsing logic for the new messageType field.
Do NOT change the method signature.

In the existing sendMessage() method, after getting
the raw response string from Gemini, add this
parsing logic:

  // Parse Gemini JSON response
  // The response is already a JSON string
  // Parse it to extract messageType and content

  ObjectMapper mapper = new ObjectMapper();
  JsonNode root = mapper.readTree(geminiRawResponse);

  String messageType = root.has("messageType")
    ? root.get("messageType").asText()
    : "clarification";

  String content = root.has("content")
    ? root.get("content").asText()
    : geminiRawResponse;

  StructuredLegalResponse structuredJson = null;

  if ("structured".equals(messageType)
      && root.has("structuredJson")
      && !root.get("structuredJson").isNull()) {

    JsonNode sj = root.get("structuredJson");

    // Parse steps array
    List<String> steps = new ArrayList<>();
    if (sj.has("steps")) {
      sj.get("steps").forEach(s ->
        steps.add(s.asText()));
    }

    // Parse laws array
    List<StructuredLegalResponse.LawCitation> laws
      = new ArrayList<>();
    if (sj.has("laws")) {
      sj.get("laws").forEach(l -> laws.add(
        new StructuredLegalResponse.LawCitation(
          l.has("name") ? l.get("name").asText() : "",
          l.has("section") ? l.get("section").asText() : ""
        )
      ));
    }

    structuredJson = StructuredLegalResponse.builder()
      .severity(getTextOrNull(sj, "severity"))
      .category(getTextOrNull(sj, "category"))
      .rights(getTextOrNull(sj, "rights"))
      .steps(steps)
      .laws(laws)
      .freeAid(getTextOrNull(sj, "freeAid"))
      .warnings(getTextOrNull(sj, "warnings"))
      .deadline(getTextOrNull(sj, "deadline"))
      .office(getTextOrNull(sj, "office"))
      .build();
  }

  // Save message to DB with structured_json
  // (existing save logic, update content field
  //  to use parsed content instead of raw response)

  // Build response
  return ChatMessageResponse.builder()
    .messageId(savedMessage.getId().toString())
    .content(content)
    .messageType(messageType)        ← NEW FIELD
    .structuredJson(structuredJson)
    .sender("proti")
    .timestamp(savedMessage.getCreatedAt())
    .build();

Add this helper method to ChatService:
  private String getTextOrNull(JsonNode node, String key) {
    return node.has(key) && !node.get(key).isNull()
      ? node.get(key).asText()
      : null;
  }

── CHANGE 4: Add structured_json to ChatMessage DB save ──

In the existing message save logic in ChatService,
when saving Proti's message to the DB, also save
the structured JSON as a string:

  if (structuredJson != null) {
    protiMessage.setStructuredJson(
      mapper.writeValueAsString(structuredJson)
    );
  }

This ensures the structured response is persisted
in the chat_messages table for history retrieval.

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
PART 2 — FRONTEND CHANGES
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

── CHANGE 5: Update Message type in ChatContext.jsx ──

Find the existing Message type/shape in ChatContext.
Add one new field. Do NOT remove existing fields.

Add to existing message object:
  messageType: "clarification" | "structured"
  // default: "clarification"

Updated message shape (keep all existing fields,
just add messageType):
  {
    id             : string,
    sender         : "user" | "proti" | "system",
    content        : string,
    inputMode      : string,
    structuredJson : object | null,
    timestamp      : Date,
    isStreaming    : boolean,
    messageType    : "clarification" | "structured"  ← NEW
  }

── CHANGE 6: Update useChat.js (or wherever
   sendMessage is called in the frontend) ──

Find the existing sendMessage function.
After getting the API response, update the
message being added to state:

  // Existing: adds Proti message to state
  // Find this dispatch/setState call and update it

  dispatch({
    type: 'ADD_MESSAGE',
    payload: {
      id            : response.messageId,
      sender        : 'proti',
      content       : response.content,
      inputMode     : null,
      structuredJson: response.structuredJson || null,
      timestamp     : new Date(response.timestamp),
      isStreaming   : false,
      messageType   : response.messageType || 'clarification'  ← NEW
    }
  })

Also update the typing indicator delay:
  // If messageType will be "structured",
  // show longer typing indicator (2500ms).
  // Otherwise normal (1200ms for development mock).

  // Since we don't know ahead of time, just use
  // a consistent 1500ms delay. The backend will
  // take naturally longer for structured responses
  // because Gemini processes more.

── CHANGE 7: Update ProtiMessage.jsx ──

Find the existing ProtiMessage component.
It currently always renders StructuredResponse
when structuredJson exists.

Update the render logic as follows.
Do NOT change any styling or existing JSX structure.
Only add a conditional:

  BEFORE (existing logic — remove this):
    {message.structuredJson && (
      <StructuredResponse data={message.structuredJson} />
    )}

  AFTER (new logic — replace with this):
    {message.messageType === 'structured'
     && message.structuredJson ? (
      <StructuredResponse data={message.structuredJson} />
    ) : null}

That is the ONLY change to ProtiMessage.jsx.
Everything else (bubble style, avatar, timestamp,
animations) stays exactly the same.

── CHANGE 8: Add Phase Indicator to ProtiMessage.jsx ──

When messageType === "structured", show a small
badge ABOVE the message bubble (before the avatar row).

Add this JSX only when messageType === "structured":

  <div className="proto-summary-badge">
    <span className="sparkle-icon">✦</span>
    সম্পূর্ণ আইনি পরামর্শ
  </div>

CSS for this badge (add to existing CSS file):

  .proto-summary-badge {
    display        : inline-flex;
    align-items    : center;
    gap            : 6px;
    background     : linear-gradient(135deg,
                       #E1F5EE, #F0FBF7);
    border         : 1px solid rgba(29,158,117,0.25);
    border-radius  : 100px;
    padding        : 4px 12px;
    font-family    : 'Inter', sans-serif;
    font-size      : 11px;
    font-weight    : 500;
    color          : #0F6E56;
    margin-bottom  : 8px;
    margin-left    : 44px;
    animation      : badgeFadeIn 300ms ease-out;
  }

  .sparkle-icon {
    color          : #1D9E75;
    font-size      : 12px;
  }

  @keyframes badgeFadeIn {
    from { opacity: 0; transform: translateY(-4px); }
    to   { opacity: 1; transform: translateY(0); }
  }

── CHANGE 9: Update TypingIndicator behavior ──

Find the existing TypingIndicator component.
Add a prop: isLongResponse (boolean, default false).

When isLongResponse is true:
  Show an additional line below the dots:
    "সম্পূর্ণ পরামর্শ তৈরি হচ্ছে..."
    Font: Hind Siliguri 12px #888780
    Animation: fadeIn 300ms after 800ms delay
    (appears after the dots have been showing
     for a moment)

CSS to add:

  .typing-preparing-text {
    font-family    : 'Hind Siliguri', sans-serif;
    font-size      : 12px;
    color          : #888780;
    margin-top     : 6px;
    opacity        : 0;
    animation      : preparingFadeIn 300ms ease-out
                     800ms forwards;
  }

  @keyframes preparingFadeIn {
    from { opacity: 0; }
    to   { opacity: 1; }
  }

In the existing useChat.js or wherever the API
call is made, when waiting for a response,
we cannot know ahead of time if it will be
"structured" or "clarification".

So instead: track a local state
  const [isLongWait, setIsLongWait] = useState(false)

  // After 1800ms of waiting, set isLongWait = true
  const longWaitTimer = setTimeout(() => {
    setIsLongWait(true)
  }, 1800)

  // Clear timer when response arrives:
  clearTimeout(longWaitTimer)
  setIsLongWait(false)

Pass isLongResponse={isLongWait} to TypingIndicator.

── CHANGE 10: Handle "structured" message
   specially in the message list scroll ──

Find the existing auto-scroll logic in
MessageList.jsx (scrollToBottom or similar).

When a new message with messageType === "structured"
is added, add a small extra scroll delay (300ms)
to account for the Structured Response Card being
taller than a normal bubble:

  useEffect(() => {
    const delay = messages[messages.length - 1]
      ?.messageType === 'structured' ? 400 : 100;

    const timer = setTimeout(() => {
      scrollToBottom();
    }, delay);

    return () => clearTimeout(timer);
  }, [messages]);

── CHANGE 11: Update ChatContext reducer ──

Find the existing ADD_MESSAGE case in the reducer.
No change needed to logic — just make sure the
new messageType field is preserved when the
message is added to state.

If the reducer spreads the payload directly
(e.g. ...action.payload) then messageType will
be included automatically. Verify this.

If the reducer explicitly lists fields, add:
  messageType: action.payload.messageType
               || 'clarification'

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
PART 3 — CONVERSATION FLOW EXAMPLE
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

After your changes, this is exactly how a
conversation should flow in the UI:

MESSAGE 1:
  User types: "আমার মালিক বেতন দিচ্ছে না"
  → User bubble appears (right, green)
  → Typing indicator (normal)
  → API returns: messageType = "clarification"
  → Proti bubble appears (left, white)
     Content: "দুঃখিত এই পরিস্থিতির জন্য।
               কত মাস ধরে বেতন পাচ্ছেন না?"
  → NO structured card. Just plain text bubble.

MESSAGE 2:
  User types: "৩ মাস"
  → User bubble appears
  → Typing indicator (normal)
  → API returns: messageType = "clarification"
  → Proti bubble: "আপনার কাছে কি বেতন স্লিপ
                   বা কোনো প্রমাণ আছে?"
  → NO structured card.

MESSAGE 3:
  User types: "হ্যাঁ, বেতন স্লিপ আছে"
  → User bubble appears
  → Typing indicator shows
  → After 1800ms: isLongWait = true
    Typing indicator shows extra text:
    "সম্পূর্ণ পরামর্শ তৈরি হচ্ছে..."
  → API returns: messageType = "structured"
  → Proti bubble appears with:
    ✦ সম্পূর্ণ আইনি পরামর্শ   ← badge
    [plain text]: "ঠিক আছে, আমি এখন আপনার
                   সম্পূর্ণ আইনি পরামর্শ
                   তৈরি করছি..."
    [Structured Response Card]:
      🟠 গুরুতর · Serious
      আপনার অধিকার...
      Steps (staggered animation)
      Info grid
      Warning box
      Deadline box
      [PDF] [কেস লগ] [দলিল তৈরি]

MESSAGE 4 (follow-up after card):
  User types: "NLASO কোথায় অবস্থিত?"
  → User bubble
  → Typing indicator (normal, no long wait text)
  → API returns: messageType = "clarification"
  → Proti bubble: plain text answer
    "NLASO-র ঢাকা অফিস পুরানা পল্টনে।
     হেল্পলাইন: 16699 (বিনামূল্যে)"
  → NO new structured card.
  → Original structured card still visible
    above in chat history.

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
PART 4 — URGENT/SENSITIVE CATEGORY FAST TRACK
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

For these categories Gemini should give
structured response on the FIRST message:
  domestic_violence | police | women | children

The system prompt already handles this.
But also add a frontend visual for urgent cases.

In ProtiMessage.jsx when severity === "urgent":
  Add a pulsing red border around the entire
  Structured Response Card:

  .structured-card-urgent {
    border         : 2px solid #E24B4A !important;
    animation      : urgentPulse 2s ease-in-out
                     3 forwards;
  }

  @keyframes urgentPulse {
    0%,100% { box-shadow: 0 0 0 0
              rgba(226,75,74,0.3); }
    50%     { box-shadow: 0 0 0 8px
              rgba(226,75,74,0); }
  }

  Also show an emergency helpline pill
  ABOVE the structured card badge for urgent:

  <div className="emergency-helpline-pill">
    🆘 জরুরি সহায়তা: 16699 · 999
  </div>

  CSS:
  .emergency-helpline-pill {
    display        : inline-flex;
    align-items    : center;
    gap            : 6px;
    background     : #FCEBEB;
    border         : 1px solid rgba(226,75,74,0.30);
    border-radius  : 100px;
    padding        : 5px 14px;
    font-family    : 'Inter', sans-serif;
    font-size      : 12px;
    font-weight    : 600;
    color          : #A32D2D;
    margin-bottom  : 6px;
    margin-left    : 44px;
    animation      : badgeFadeIn 300ms ease-out;
  }

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
PART 5 — MOCK UPDATE FOR DEVELOPMENT
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

Find the existing mockApi.js or mockResponse
in the frontend (used when backend is not ready).

Update it to simulate the new flow:

  export const getMockResponse = (
    messageContent,
    messageCount
  ) => {

    // messageCount = how many messages sent so far
    // in this session (tracked in ChatContext)

    // First 2 messages → clarification
    if (messageCount <= 2) {
      const questions = [
        "কত মাস ধরে এই সমস্যা?",
        "আপনার কাছে কি কোনো প্রমাণ বা কাগজপত্র আছে?"
      ]
      return {
        messageId  : "mock-" + Date.now(),
        content    : questions[messageCount - 1]
                     || questions[0],
        messageType: "clarification",
        structuredJson: null,
        sender     : "proti",
        timestamp  : new Date().toISOString()
      }
    }

    // 3rd message onwards → structured response
    return {
      messageId  : "mock-" + Date.now(),
      content    : "ঠিক আছে, আমি এখন আপনার সম্পূর্ণ আইনি পরামর্শ তৈরি করছি...",
      messageType: "structured",
      structuredJson: {
        severity : "serious",
        category : "শ্রম অধিকার",
        rights   : "বাংলাদেশ শ্রম আইন ২০০৬ এর ধারা ১৩২ অনুযায়ী আপনি অপ্রদত্ত বেতন দাবি করতে পারবেন।",
        steps    : [
          "বেতন স্লিপ ও প্রমাণ সংগ্রহ করুন।",
          "মালিককে লিখিত নোটিশ পাঠান।",
          "স্থানীয় শ্রম আদালতে আবেদন করুন।",
          "NLASO হেল্পলাইন 16699 কল করুন।"
        ],
        laws     : [
          { name: "Bangladesh Labour Act",
            section: "Section 132" }
        ],
        freeAid  : "NLASO হেল্পলাইন: 16699",
        warnings : "দালালকে কোনো টাকা দেবেন না।",
        deadline : "ঘটনার তারিখ থেকে সর্বোচ্চ ১২ মাস।",
        office   : "ঢাকা শ্রম আদালত, পুরানা পল্টন"
      },
      sender   : "proti",
      timestamp: new Date().toISOString()
    }
  }

Also add messageCount tracking to ChatContext:

  In the existing state shape, add:
    messageCount: 0

  In the ADD_MESSAGE reducer case, add:
    messageCount: action.payload.sender === 'user'
      ? state.messageCount + 1
      : state.messageCount

  Pass messageCount to the mock function call.

  On START_SESSION or CLEAR_SESSION action,
  reset messageCount to 0.

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
SUMMARY OF ALL FILES CHANGED
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

Backend (4 changes):
  ChatMessageResponse.java  → add messageType field
  GeminiService.java        → replace system prompt
  ChatService.java          → parse JSON response,
                              extract messageType
  ChatMessage.java          → verify structured_json
                              column saves correctly

Frontend (7 changes):
  ChatContext.jsx           → add messageType to
                              message shape +
                              messageCount to state
  useChat.js                → pass messageType from
                              API response + add
                              isLongWait timer
  ProtiMessage.jsx          → conditional structured
                              card + badges
  TypingIndicator.jsx       → add isLongResponse prop
                              + preparing text
  MessageList.jsx           → update scroll delay
                              for structured messages
  mockApi.js                → simulate 2-message
                              clarification flow
  ChatContext reducer       → reset messageCount
                              on new session

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
FINAL REQUIREMENTS — NON-NEGOTIABLE
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

1.  Do NOT rebuild any existing component.
    Only make the exact changes listed above.

2.  Every existing animation must still work.
    Do not remove or change any @keyframes.

3.  The Structured Response Card component
    (StructuredResponse.jsx) must NOT be changed.
    Only when and how it is shown changes.

4.  The plain text Proti bubble must look
    exactly the same as before — same white card,
    same avatar, same border-radius, same shadow.
    The only difference is it has no
    Structured Card inside it when
    messageType = "clarification".

5.  The "✦ সম্পূর্ণ আইনি পরামর্শ" badge must
    appear ABOVE the bubble, not inside it.
    Left-aligned with the bubble (margin-left: 44px
    to account for the Proti avatar width).

6.  The emergency helpline pill for urgent cases
    must appear ABOVE the badge, not below it.
    Order from top to bottom:
      🆘 emergency pill (urgent only)
      ✦ সম্পূর্ণ আইনি পরামর্শ badge (structured only)
      [Proti avatar + white bubble with card inside]

7.  Mock flow must work exactly:
    Message 1 → clarification question
    Message 2 → clarification question
    Message 3+ → structured response card

8.  After structured card is shown, further
    messages should show plain bubbles only.
    The original structured card stays in
    chat history and is NOT removed.

9.  isLongWait timer must be cleared properly
    when component unmounts or session resets
    to prevent memory leaks.

10. messageCount must reset to 0 when a new
    chat session is started (new conversation).