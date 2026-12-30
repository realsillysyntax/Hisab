package com.zakiahasan.hisab.companion

enum class CompanionTopic {
    BILLS_UPCOMING,
    BILLS_CLEAR,
    DEBTS_LENT,
    DEBTS_BORROWED,
    DEBTS_CLEAR,
    GOALS_EARLY,
    GOALS_MID,
    GOALS_NEARLY,
    GOALS_COMPLETE,
    SAVINGS_START,
    SAVINGS_STEADY,
    BUDGET_ON_TRACK,
    BUDGET_TIGHT,
    BUDGET_OVER,
}

data class CompanionLine(
    val id: String,
    val topic: CompanionTopic,
    val titleEn: String,
    val bodyEn: String,
    val titleBn: String,
    val bodyBn: String,
)

data class FriendReminderPreset(
    val id: String,
    val labelEn: String,
    val labelBn: String,
    val messageEn: (senderName: String, amountLabel: String, contextTitle: String) -> String,
    val messageBn: (senderName: String, amountLabel: String, contextTitle: String) -> String,
)

/**
 * Curated, culturally natural Bangladeshi Bengali & English dialogue library.
 * Every line is warm, encouraging, and non-judgmental—zero guilt, zero pressure, zero machine-style wording.
 */
object CompanionDialogueLibrary {
    val lines: List<CompanionLine> = listOf(
        // BILLS_UPCOMING
        CompanionLine("bill_up_1", CompanionTopic.BILLS_UPCOMING, "Heads-up on bills", "A couple of bills are peeking around the corner—taking care of them early keeps the week light.", "বিলের হালকা মনে করিয়ে দেওয়া", "কয়েকটা বিল সামনেই আছে—সুবিধামতো দিয়ে দিলে পুরো সপ্তাহটা নিশ্চিন্তে কাটবে।"),
        CompanionLine("bill_up_2", CompanionTopic.BILLS_UPCOMING, "Stay one step ahead", "No rush at all, just keeping your upcoming bills neatly lined up so nothing sneaks past.", "আগে থেকেই গুছিয়ে রাখুন", "তাড়াহুড়োর কিছু নেই, সামনে যে বিলগুলো আছে সেগুলো সাজিয়ে রেখেছি যাতে ভুলে না যান।"),
        CompanionLine("bill_up_3", CompanionTopic.BILLS_UPCOMING, "Smooth sailing soon", "Once your upcoming bills are ticked off, you'll know exactly what's freely yours.", "নিশ্চিন্তে হিসাব মেলান", "সামনের বিলগুলো শেষ হলেই পরিষ্কার বুঝে যাবেন হাতে নিশ্চিন্তে কত টাকা থাকছে।"),
        CompanionLine("bill_up_4", CompanionTopic.BILLS_UPCOMING, "Gentle bill check", "A quick glance at your due dates today can save a hurried scramble later.", "এক নজরে তারিখ দেখে নিন", "আজ একবার তারিখগুলো চোখ বুলিয়ে নিলে শেষ মুহূর্তের ঝামেলাটা একদম থাকবে না।"),
        CompanionLine("bill_up_5", CompanionTopic.BILLS_UPCOMING, "Planned & calm", "You already tracked these bills—that's half the calm right there.", "সবকিছু হাতের নাগালেই", "বিলগুলো আগে থেকে লিখে রেখেছেন—এটাই তো অর্ধেক মানসিক স্বস্তি!"),

        // BILLS_CLEAR
        CompanionLine("bill_ok_1", CompanionTopic.BILLS_CLEAR, "All bills calm", "Nothing pressing right now. Enjoy a lighter week!", "সব বিল ঠিকঠাক", "এই মুহূর্তে কোনো তাড়া নেই—এখন নিশ্চিন্তে দিনটা উপভোগ করুন!"),
        CompanionLine("bill_ok_2", CompanionTopic.BILLS_CLEAR, "Clear calendar", "No urgent bills waiting in line. Great habit keeping things tidy.", "ফাঁকা ও পরিষ্কার", "সামনে কোনো জরুরি বিল আটকে নেই। এভাবেই গুছিয়ে চলা দারুণ।"),
        CompanionLine("bill_ok_3", CompanionTopic.BILLS_CLEAR, "Breathe easy", "Every upcoming bill is comfortably handled or still far away.", "স্বস্তির নিশ্বাস", "আপনার সব নিয়মিত বিলই ঠিকমতো সামলে রেখেছেন বা এখনও অনেক সময় বাকি।"),
        CompanionLine("bill_ok_4", CompanionTopic.BILLS_CLEAR, "Nicely organized", "Your recurring schedule looks calm and predictable.", "খুব সুন্দরভাবে সাজানো", "আপনার নিয়মিত পেমেন্টের তালিকা একদম গোছানো আছে।"),

        // DEBTS_LENT (money others owe you)
        CompanionLine("debt_l_1", CompanionTopic.DEBTS_LENT, "Gentle follow-up?", "A kind, lighthearted nudge can help clear receivables without making things awkward.", "মিষ্টি করে মনে করিয়ে দেবেন?", "বন্ধুদের সাথে সম্পর্ক ঠিক রেখেই হাসিমুখে একটা হালকা রিমাইন্ডার পাঠানো যায়।"),
        CompanionLine("debt_l_2", CompanionTopic.DEBTS_LENT, "Money on the way", "Tracking what you lent keeps friendships relaxed and memories crystal clear.", "হিসাব পরিষ্কার থাকুক", "কাকে কত দিয়েছেন তা লিখে রাখলে সম্পর্কও ভালো থাকে, মাথাতেও চাপ পড়ে না।"),
        CompanionLine("debt_l_3", CompanionTopic.DEBTS_LENT, "Kindness noted", "Helping someone out feels good—and checking in gently when you're ready is totally fine.", "সহযোগিতার হিসাব", "কাউকে প্রয়োজনের সময় সাহায্য করা দারুণ কাজ। সময়মতো ভদ্রভাবে মনে করিয়ে দেওয়াও স্বাভাবিক।"),
        CompanionLine("debt_l_4", CompanionTopic.DEBTS_LENT, "Friendly check-in", "Whenever it suits you, a cheerful reminder message is just one tap away.", "সহজ রিমাইন্ডার", "আপনার যখন সুবিধা মনে হবে, এক ট্যাপেই একটা বন্ধুত্বপূর্ণ বার্তা পাঠাতে পারবেন।"),

        // DEBTS_BORROWED (money you owe)
        CompanionLine("debt_b_1", CompanionTopic.DEBTS_BORROWED, "One step at a time", "Even small partial repayments lighten the load nicely. Go at your pace.", "ধীরে ধীরে এগোলেই হবে", "একবারে না পারলেও ছোট ছোট অংশে শোধ করলে চাপ অনেক কমে যায়।"),
        CompanionLine("debt_b_2", CompanionTopic.DEBTS_BORROWED, "Honest tracking counts", "Seeing what you owe clearly is a real sign of control, never something to feel bad about.", "পরিষ্কার হিসাবই শক্তি", "দেনা স্পষ্ট করে লিখে রাখা মানেই আপনি পরিস্থিতি সামলে নিচ্ছেন—এতে লজ্জার কিছু নেই।"),
        CompanionLine("debt_b_3", CompanionTopic.DEBTS_BORROWED, "Room to breathe", "Setting aside a small slice each cycle makes repayments surprisingly painless.", "প্ল্যান করলে সহজ", "প্রতি মাসে অল্প অল্প করে আলাদা রাখলেই শোধ দেওয়াটা অনেক সহজ হয়ে যায়।"),
        CompanionLine("debt_b_4", CompanionTopic.DEBTS_BORROWED, "Steady plan", "No stress—pick a comfortable date and chip away smoothly.", "নিজের গতিতে চলুন", "অযথা চিন্তা নয়—নিজের সুবিধামতো একটা দিন ধরে ধীরেসুস্থে এগিয়ে যান।"),

        // DEBTS_CLEAR
        CompanionLine("debt_c_1", CompanionTopic.DEBTS_CLEAR, "All squared up", "Zero pending debts! That's a genuinely great feeling.", "সব হিসাব শোধ!", "কোনো দেনা বা পাওনা বাকি নেই—মনটা সত্যিই হালকা লাগছে, তাই না?"),
        CompanionLine("debt_c_2", CompanionTopic.DEBTS_CLEAR, "Clean slate", "Everything is settled and peaceful. Keep enjoying that clarity.", "একদম পরিষ্কার খাতা", "সব হিসাব-নিকাশ মীমাংসা হয়ে গেছে। এই স্বস্তিটা ধরে রাখুন।"),
        CompanionLine("debt_c_3", CompanionTopic.DEBTS_CLEAR, "Light & free", "No IOUs lingering on your mind right now.", "কোনো ঝামেলা নেই", "এই মুহূর্তে কোনো বাকি-বকেয়ার চাপ নেই। দারুণ!"),

        // GOALS_EARLY (< 30%)
        CompanionLine("goal_e_1", CompanionTopic.GOALS_EARLY, "Every great goal starts here", "The first step is always the hardest—and you've already taken it.", "শুরুটাই আসল", "যেকোনো বড় লক্ষ্যের সবচেয়ে কঠিন ধাপ হলো শুরু করা—সেটা আপনি করে ফেলেছেন!"),
        CompanionLine("goal_e_2", CompanionTopic.GOALS_EARLY, "Small drops fill the jar", "Even tiny contributions build momentum when you keep coming back.", "ছোট্ট জমাই বড় হয়", "একটু একটু করে জমালেও সময়ের সাথে দারুণ একটা অঙ্ক দাঁড়িয়ে যায়।"),
        CompanionLine("goal_e_3", CompanionTopic.GOALS_EARLY, "Planting the seed", "You gave your dream a name and a target. Let consistency do the magic.", "স্বপ্নের শুরু", "নিজের লক্ষ্যটাকে একটা নাম দিয়েছেন—এখন শুধু মাঝেমধ্যে একটু যোগ করলেই হবে।"),
        CompanionLine("goal_e_4", CompanionTopic.GOALS_EARLY, "No hurry needed", "Progress doesn't have to be loud to be real.", "তাড়াহুড়োর দরকার নেই", "ধীরে এগোলেও সেটা সত্যিকারের অগ্রগতি। নিজের মতো করে চালিয়ে যান।"),

        // GOALS_MID (30%–74%)
        CompanionLine("goal_m_1", CompanionTopic.GOALS_MID, "Lovely momentum", "You're steadily cruising through the middle stretch—keep it calm and consistent.", "দারুণ গতি!", "মাঝপথটা খুব সুন্দরভাবে এগোচ্ছে। এভাবেই স্বাভাবিকভাবে চালিয়ে যান।"),
        CompanionLine("goal_m_2", CompanionTopic.GOALS_MID, "Halfway spirit", "Every deposit here moves your future self closer to smiling.", "চমৎকার ধারাবাহিকতা", "প্রতিটা ছোট জমা আপনাকে লক্ষ্যের আরেকটু কাছাকাছি নিয়ে যাচ্ছে।"),
        CompanionLine("goal_m_3", CompanionTopic.GOALS_MID, "Quietly winning", "Steady habits beat sudden sprints every single time.", "নীরবে এগিয়ে যাচ্ছেন", "একদিনে বড় কিছুর চেয়ে নিয়মিত অল্প সঞ্চয়ই আসল জাদু দেখায়।"),
        CompanionLine("goal_m_4", CompanionTopic.GOALS_MID, "Looking solid", "Your future plans are already thanking you for showing up.", "দারুণ লাগছে", "আপনার ভবিষ্যতের পরিকল্পনাগুলো দেখে সত্যিই ভালো লাগছে!"),

        // GOALS_NEARLY (75%–99%)
        CompanionLine("goal_n_1", CompanionTopic.GOALS_NEARLY, "Finish line in sight!", "You're so close now—just a little more patience and it's yours.", "লক্ষ্য একদম হাতের কাছে!", "আর একটুখানি বাকি—তারপরই আপনার লক্ষ্যটা পুরোপুরি পূরণ হয়ে যাবে।"),
        CompanionLine("goal_n_2", CompanionTopic.GOALS_NEARLY, "Almost there", "Take a moment to appreciate how far you've come already.", "প্রায় হয়ে গেছে!", "শুরুর দিনটার কথা ভাবুন—কতটা পথ ইতিমধ্যে পাড়ি দিয়ে ফেলেছেন!"),
        CompanionLine("goal_n_3", CompanionTopic.GOALS_NEARLY, "Final gentle stretch", "No pressure, you've practically nailed this goal.", "শেষের সুন্দর ধাপ", "কোনো চাপ নেই—এই লক্ষ্যটা প্রায় আপনার মুঠোয় চলে এসেছে।"),

        // GOALS_COMPLETE (100%)
        CompanionLine("goal_c_1", CompanionTopic.GOALS_COMPLETE, "You did it!", "Target reached! Celebrate the consistency that got you here.", "অভিনন্দন, করে দেখিয়েছেন!", "আপনার সঞ্চয়ের লক্ষ্য পূরণ হয়েছে! এই পরিশ্রমটা সত্যিই প্রশংসার।"),
        CompanionLine("goal_c_2", CompanionTopic.GOALS_COMPLETE, "Milestone unlocked", "Goal complete—feels awesome seeing a plan come alive, doesn't it?", "লক্ষ্য পূরণ হয়েছে", "একটা পরিকল্পনা বাস্তবে রূপ নিলে যে আনন্দ লাগে, সেটা উপভোগ করুন!"),
        CompanionLine("goal_c_3", CompanionTopic.GOALS_COMPLETE, "Ready for the next dream?", "Take a proud pause before dreaming up your next milestone.", "পরের স্বপ্নটা কী?", "একটু নিজেকে বাহবা দিন, তারপর সুবিধামতো নতুন লক্ষ্য ঠিক করুন।"),

        // SAVINGS_START
        CompanionLine("sav_s_1", CompanionTopic.SAVINGS_START, "Start softly", "Even saving the price of one cup of tea counts when you're building the habit.", "এক কাপ চায়ের টাকা থেকেই শুরু", "অভ্যাস তৈরি করতে বড় অঙ্ক লাগে না—সামান্য কিছু জমিয়ে শুরু করাটাই আসল।"),
        CompanionLine("sav_s_2", CompanionTopic.SAVINGS_START, "Zero pressure savings", "Save what fits comfortably this month; you can always adjust next time.", "যতটুকু স্বচ্ছন্দ, ততটুকুই", "এই মাসে যতটুকু আরামে রাখা যায় ততটুকুই রাখুন—পরে ইচ্ছামতো বাড়াবেন।"),
        CompanionLine("sav_s_3", CompanionTopic.SAVINGS_START, "A cushion for calm", "Your first savings goal acts like an umbrella before the rain.", "বৃষ্টির আগে ছাতা", "অল্প কিছু জমানো টাকাও হঠাৎ দরকারের সময় দারুণ শান্তি দেয়।"),

        // SAVINGS_STEADY
        CompanionLine("sav_g_1", CompanionTopic.SAVINGS_STEADY, "Peace-of-mind fund growing", "Every saved taka gives you a little more freedom and calm.", "মনের শান্তি বাড়ছে", "জমানো প্রতিটা টাকা আপনাকে আরেকটু স্বাধীনতা আর স্বস্তি দেয়।"),
        CompanionLine("sav_g_2", CompanionTopic.SAVINGS_STEADY, "Great rhythm", "Keeping savings alive alongside daily life takes real thoughtfulness.", "সুন্দর ছন্দ", "দৈনন্দিন খরচের পাশাপাশি সঞ্চয় চালু রাখা সত্যিই প্রশংসনীয়।"),
        CompanionLine("sav_g_3", CompanionTopic.SAVINGS_STEADY, "Building your safety net", "Slow, steady savings turn surprises into minor bumps.", "নিরাপত্তার বলয়", "নিয়মিত সঞ্চয় থাকলে হঠাৎ কোনো খরচও আর বড় দুশ্চিন্তা হয়ে দাঁড়ায় না।"),

        // BUDGET_ON_TRACK
        CompanionLine("bud_ok_1", CompanionTopic.BUDGET_ON_TRACK, "Pacing smoothly", "You're spending comfortably within your plan. Nice rhythm!", "খুব ভালো ছন্দে আছেন", "আপনার খরচ এখন বাজেটের ভেতরেই আরামে চলছে—দারুণ ব্যালেন্স!"),
        CompanionLine("bud_ok_2", CompanionTopic.BUDGET_ON_TRACK, "Mindful & balanced", "Enjoying life while keeping an eye on the numbers—that's the sweet spot.", "সচেতন ও স্বচ্ছন্দ", "জীবন উপভোগ করেও হিসাব ঠিক রাখা—এটাই তো আসল স্মার্টনেস।"),
        CompanionLine("bud_ok_3", CompanionTopic.BUDGET_ON_TRACK, "On track today", "Your safe-to-spend pace looks steady for the rest of this period.", "সব ঠিক পথে", "বাকি দিনগুলোর জন্য আপনার খরচের গতি একদম সন্তোষজনক আছে।"),
        CompanionLine("bud_ok_4", CompanionTopic.BUDGET_ON_TRACK, "Calm control", "No tight corners right now—keep making thoughtful choices.", "হিসাব হাতের মুঠোয়", "এই মুহূর্তে কোনো চাপ নেই, এভাবেই বুঝেশুনে এগোতে থাকুন।"),

        // BUDGET_TIGHT (75%–99%)
        CompanionLine("bud_t_1", CompanionTopic.BUDGET_TIGHT, "Getting cozy with your limit", "Still room left! A couple of lighter spending days will keep everything smooth.", "সীমার কাছাকাছি", "এখনও কিছু জায়গা বাকি আছে—পরের দু-একদিন একটু হালকা খরচ করলেই সব সামলে যাবে।"),
        CompanionLine("bud_t_2", CompanionTopic.BUDGET_TIGHT, "Friendly pace check", "You're nearing the end of this budget—worth picking what matters most today.", "গতি একটু দেখার সময়", "বাজেটের শেষের দিকে চলে এসেছেন—আজ সবচেয়ে দরকারি খরচটা বেছে নিলেই হবে।"),
        CompanionLine("bud_t_3", CompanionTopic.BUDGET_TIGHT, "Almost full circle", "Not a warning, just a calm nudge so your final days feel comfortable.", "সতর্কতা নয়, শুধু খেয়াল", "এটা কোনো ভয়ের কথা নয়—শেষ দিনগুলো যাতে স্বচ্ছন্দে কাটে তাই একটু মনে করিয়ে দিলাম।"),
        CompanionLine("bud_t_4", CompanionTopic.BUDGET_TIGHT, "Choose the joys that count", "Tiny pauses before extra buys can stretch this remaining balance nicely.", "বুঝেশুনে বাছাই করুন", "অপ্রয়োজনীয় খরচে একটু বিরতি নিলেই অবশিষ্ট ব্যালেন্সে আরামে মাস চলে যাবে।"),

        // BUDGET_OVER (>= 100%)
        CompanionLine("bud_o_1", CompanionTopic.BUDGET_OVER, "Life happens—zero guilt", "Going over happens to everyone. Take a calm peek and adjust the plan to fit real life.", "হয় মাঝেমধ্যে—চিন্তা করবেন না", "মাঝেমধ্যে বাজেট ছাড়িয়ে যাওয়া খুবই স্বাভাবিক। মন খারাপ না করে পরের প্ল্যানটা একটু সাজিয়ে নিন।"),
        CompanionLine("bud_o_2", CompanionTopic.BUDGET_OVER, "A plan is flexible", "Budgets are guides, not strict rules. Rebalancing today is a smart move.", "বাজেট আপনার সুবিধার জন্য", "বাজেট কোনো কঠিন নিয়ম নয়, বরং একটা গাইড। পরিস্থিতি বুঝে মানিয়ে নেওয়াটাই বুদ্ধিমানের কাজ।"),
        CompanionLine("bud_o_3", CompanionTopic.BUDGET_OVER, "Fresh look, fresh week", "Every extra expense teaches us something useful for next cycle.", "পরের বার আরও সহজ হবে", "এই মাসের অভিজ্ঞতা আপনাকে পরের মাসের হিসাবটা আরও ভালোভাবে সাজাতে সাহায্য করবে।"),
        CompanionLine("bud_o_4", CompanionTopic.BUDGET_OVER, "Reset gently", "No shame in adjusting numbers—what matters is staying aware, and you are!", "মন খুলে সমন্বয় করুন", "সংখ্যাটা বদলে নেওয়াতে দোষের কিছু নেই—আপনি যে খোঁজ রাখছেন, সেটাই বড় ব্যাপার।"),
    )

    val friendReminderPresets: List<FriendReminderPreset> = listOf(
        FriendReminderPreset(
            id = "chai_nudge",
            labelEn = "Chai-time gentle nudge",
            labelBn = "চায়ের আড্ডায় মনে করিয়ে দেওয়া",
            messageEn = { sender, amt, ctx -> "Hey! $sender here with a friendly chai-time nudge about $amt ($ctx). Whenever it's easy for you!" },
            messageBn = { sender, amt, ctx -> "হাই! $sender বলছি—চায়ের কাপে চুমুক দিতে দিতে মনে পড়ল, $ctx বাবদ $amt বাকি ছিল। সুবিধামতো দিও, কোনো তাড়া নেই!" },
        ),
        FriendReminderPreset(
            id = "memory_helper",
            labelEn = "Helping our busy brains",
            labelBn = "ব্যস্ত মনে একটু টোকা",
            messageEn = { sender, amt, ctx -> "Just helping both our busy memories out! $amt for $ctx is still open whenever you get a moment." },
            messageBn = { sender, amt, ctx -> "দুইজনেরই ব্যস্ত মাথা—তাই ছোট্ট করে মনে করিয়ে দিলাম! $ctx বাবদ $amt বাকি আছে, সময়মতো দেখে নিও।" },
        ),
        FriendReminderPreset(
            id = "wallet_wink",
            labelEn = "Playful wallet wink",
            labelBn = "মজার একটু ইশারা",
            messageEn = { sender, amt, ctx -> "My wallet says hi and quietly remembers $amt ($ctx). No rush—just smiling your way!" },
            messageBn = { sender, amt, ctx -> "আমার মানিব্যাগ সালাম দিয়েছে আর আস্তে করে $ctx-এর $amt-এর কথা মনে করিয়ে দিয়েছে। একদমই তাড়া নেই, হাসিমুখেই দিও!" },
        ),
        FriendReminderPreset(
            id = "simple_polite",
            labelEn = "Short & polite",
            labelBn = "সংক্ষিপ্ত ও ভদ্র",
            messageEn = { sender, amt, ctx -> "Friendly reminder from $sender: $amt for $ctx whenever convenient. Thanks a lot!" },
            messageBn = { sender, amt, ctx -> "$sender-এর পক্ষ থেকে বিনীত রিমাইন্ডার: সুবিধামতো $ctx বাবদ $amt পাঠিয়ে দিলে খুব উপকার হয়। ধন্যবাদ!" },
        ),
        FriendReminderPreset(
            id = "next_hangout",
            labelEn = "Before our next hangout",
            labelBn = "পরের আড্ডার আগে",
            messageEn = { sender, amt, ctx -> "Let's settle $amt ($ctx) before the next hangout bill hits us! Sent with good vibes by $sender." },
            messageBn = { sender, amt, ctx -> "পরের আড্ডার নতুন বিল আসার আগেই $ctx বাবদ $amt মিটিয়ে ফেলি? হাসিমুখে মনে করিয়ে দিল $sender।" },
        ),
    )

    /**
     * Youthful, upbeat, encouraging Student Mode companion lines (EN & Bangladeshi BN).
     */
    val studentLines: List<CompanionLine> = listOf(
        CompanionLine("stu_bill_up_1", CompanionTopic.BILLS_UPCOMING, "Quick ping before due day!", "Net, hostel, or subscription coming up—paying early keeps hangout money worry-free.", "বিল দেওয়ার ছোট্ট রিমাইন্ডার!", "নেট বিল, হোস্টেল বা সাবস্ক্রিপশন সামনে—আগেই মিটিয়ে ফেললে আড্ডার টাকা একদম নিশ্চিন্ত!"),
        CompanionLine("stu_bill_ok_1", CompanionTopic.BILLS_CLEAR, "All bills chilled!", "Nothing due right now. Your wallet gets a happy little break this week.", "সব বিল একদম ক্লিয়ার!", "কোনো বিল বাকি নেই—এই সপ্তাহটা নিশ্চিন্তে ক্লাস আর আড্ডায় কাটাও!"),
        CompanionLine("stu_debt_l_1", CompanionTopic.DEBTS_LENT, "Buddy owes you a snack fund", "Send a chill reminder whenever you're ready—no awkwardness, just clean splits.", "বন্ধুর কাছে পাওনা আছে", "যখন সুবিধা মনে হবে, হালকা একটা মজার রিমাইন্ডার পাঠিয়ে দাও—কোনো ঝামেলা নেই!"),
        CompanionLine("stu_debt_b_1", CompanionTopic.DEBTS_BORROWED, "Tiny step, zero stress", "Returning even a bit from this week's allowance keeps your friend circle super smooth.", "অল্প অল্পে মিটে যাবে", "হাতখরচ থেকে একটু একটু করে শোধ করে দিলে বন্ধুত্বও সুন্দর, মাথাও হালকা!"),
        CompanionLine("stu_debt_c_1", CompanionTopic.DEBTS_CLEAR, "Zero IOUs! Squad clean!", "No pending friend splits or dues. That feels awesome.", "একদম ক্লিন হিসাব!", "কারও কাছে কোনো বাকি নেই—দারুণ শান্তি!"),
        CompanionLine("stu_goal_e_1", CompanionTopic.GOALS_EARLY, "First coins in the jar!", "Saving from pocket money is a real superpower. Keep adding tiny wins.", "স্বপ্নের জারে প্রথম কয়েন!", "হাতখরচ থেকে জমানো শুরু করেছ—এটাই আসল স্মার্ট মুভ!"),
        CompanionLine("stu_goal_m_1", CompanionTopic.GOALS_MID, "Look at you cruising!", "Halfway vibes! One skipped impulse snack at a time adds up crazy fast.", "দারুণ স্পিডে এগোচ্ছ!", "মাঝপথে চলে এসেছ—মাঝে মাঝে একটা ছোট খরচ বাঁচালেই লক্ষ্য আরও কাছে!"),
        CompanionLine("stu_goal_n_1", CompanionTopic.GOALS_NEARLY, "Whoa, finish line alert!", "You're super close to crushing this goal—almost high-five time!", "একদম ফিনিশ লাইনে!", "আর মাত্র একটুখানি—তারপরই তোমার লক্ষ্য ডান!"),
        CompanionLine("stu_goal_c_1", CompanionTopic.GOALS_COMPLETE, "Boom! Goal unlocked!", "You actually pulled it off! Celebrate smartly and pick your next fun target.", "বুম! লক্ষ্য পূরণ!", "তুমি সত্যিই করে দেখিয়েছ! এখন নিজেকে একটা ছোট্ট বাহবা দাও।"),
        CompanionLine("stu_sav_s_1", CompanionTopic.SAVINGS_START, "Start with tea money", "Even setting aside 50 taka from allowance builds the coolest future habit.", "এক কাপ চায়ের টাকা থেকেই শুরু", "হাতখরচ থেকে ৫০ টাকা সরালেও দারুণ একটা অভ্যাস তৈরি হয়!"),
        CompanionLine("stu_sav_g_1", CompanionTopic.SAVINGS_STEADY, "Future-you is grinning!", "Every taka you stash gives you more freedom for trips, gear, or surprises.", "ভবিষ্যতের জন্য দারুণ বুস্ট!", "জমানো প্রতিটা টাকা ট্রিপ, গ্যাজেট বা দরকারি সময়ে বড় কাজে আসবে।"),
        CompanionLine("stu_bud_ok_1", CompanionTopic.BUDGET_ON_TRACK, "Nice pocket-money flow!", "You're pacing your daily spending like a pro. Keep those good vibes rolling!", "হাতখরচ একদম স্মার্টভাবে চলছে!", "প্রতিদিনের খরচের গতি দারুণ আছে—এভাবেই চালিয়ে যাও!"),
        CompanionLine("stu_bud_t_1", CompanionTopic.BUDGET_TIGHT, "Snack check! Getting close", "Your budget's getting cozy—a couple of light spend days will keep the week breezy.", "একটু ব্রেক দেওয়ার সময়!", "বাজেট প্রায় শেষের দিকে—দু-একদিন হালকা খরচ করলে মাসটা আরামে কাটবে!"),
        CompanionLine("stu_bud_o_1", CompanionTopic.BUDGET_OVER, "No biggie, bounce back!", "Every student goes over budget sometimes. Tweak the number and keep tracking!", "কোনো ব্যাপার না, আবার শুরু!", "মাঝেমধ্যে হাতখরচ একটু বেশি হয়েই যায়। মন খারাপ না করে পরের সপ্তাহটা সাজিয়ে নাও!"),
    )

    /**
     * Concise, analytical, executive Professional Mode companion lines (EN & Bangladeshi BN).
     */
    val professionalLines: List<CompanionLine> = listOf(
        CompanionLine("pro_bill_up_1", CompanionTopic.BILLS_UPCOMING, "Scheduled obligations pending", "Recurring commitments fall due shortly. Clear early to preserve cash-flow predictability.", "আসন্ন নির্ধারিত দায়বদ্ধতা", "নিয়মিত বিলগুলোর পরিশোধের তারিখ নিকটবর্তী। নগদ প্রবাহ স্থিতিশীল রাখতে আগাম সমন্বয় করুন।"),
        CompanionLine("pro_bill_ok_1", CompanionTopic.BILLS_CLEAR, "Obligations current", "Zero urgent recurring commitments within the 5-day window. Operating runway is clear.", "সকল বিল হালনাগাদ", "আগামী ৫ দিনে কোনো জরুরি নির্ধারিত বিল নেই। আপনার আর্থিক প্রবাহ স্বাভাবিক রয়েছে।"),
        CompanionLine("pro_debt_l_1", CompanionTopic.DEBTS_LENT, "Open receivables tracked", "Outstanding client or personal receivables remain open. Send a structured follow-up when ready.", "বকেয়া পাওনা পর্যবেক্ষণে", "আপনার বকেয়া পাওনা এখনো অনিষ্পত্তি অবস্থায় আছে। সুবিধামতো পেশাদার ফলো-আপ পাঠাতে পারেন।"),
        CompanionLine("pro_debt_b_1", CompanionTopic.DEBTS_BORROWED, "Liability schedule active", "Active payables are factored into net position. Partial scheduled payments reduce monthly burden.", "দায় ও পরিশোধের সময়সূচি", "সক্রিয় দেনাগুলো নিট ব্যালেন্সে হিসাব করা হচ্ছে। কিস্তিতে পরিশোধে মাসিক চাপ কমে আসে।"),
        CompanionLine("pro_debt_c_1", CompanionTopic.DEBTS_CLEAR, "Balance sheet clear", "No open receivables or liabilities recorded. Net liquidity reflects unencumbered capital.", "দেনা-পাওনা শূন্য", "কোনো বকেয়া দেনা বা পাওনা নেই। আপনার বর্তমান তারল্য সম্পূর্ণ দায়মুক্ত।"),
        CompanionLine("pro_goal_e_1", CompanionTopic.GOALS_EARLY, "Reserve initialized", "Capital reserve is active in early accumulation. Automate regular transfers to compound velocity.", "সঞ্চয় তহবিল সূচিত", "লক্ষ্যমাত্রা তহবিল প্রাথমিক পর্যায়ে রয়েছে। নিয়মিত জমা নিশ্চিত করলে গতি বৃদ্ধি পাবে।"),
        CompanionLine("pro_goal_m_1", CompanionTopic.GOALS_MID, "Mid-target allocation", "Savings reserve is progressing steadily through the midpoint. Maintain current contribution rate.", "মধ্যবর্তী অগ্রগতি", "সঞ্চয় লক্ষ্যমাত্রা স্থিতিশীল গতিতে মাঝপথে পৌঁছেছে। বর্তমান হার বজায় রাখুন।"),
        CompanionLine("pro_goal_n_1", CompanionTopic.GOALS_NEARLY, "Final allocation tranche", "Target funding is approaching 100% completion. Prepare next capital priority.", "লক্ষ্যমাত্রার চূড়ান্ত ধাপ", "তহবিল প্রায় পূর্ণ হতে চলেছে। পরবর্তী আর্থিক অগ্রাধিকার নির্ধারণ করে রাখতে পারেন।"),
        CompanionLine("pro_goal_c_1", CompanionTopic.GOALS_COMPLETE, "Target fully funded", "100% of allocated reserve achieved. Review liquidity surplus for reinvestment or buffer.", "লক্ষ্যমাত্রা পূর্ণ", "নির্ধারিত সঞ্চয় লক্ষ্য সম্পূর্ণ হয়েছে। উদ্বৃত্ত তারল্য নতুন পরিকল্পনায় যুক্ত করতে পারেন।"),
        CompanionLine("pro_sav_s_1", CompanionTopic.SAVINGS_START, "Establish liquidity buffer", "Allocating a baseline monthly percentage establishes measurable financial resilience.", "তারল্য রিজার্ভ গড়ে তুলুন", "মাসিক আয়ের একটি নির্দিষ্ট অংশ আলাদা রাখলে দীর্ঘমেয়াদি আর্থিক নিরাপত্তা নিশ্চিত হয়।"),
        CompanionLine("pro_sav_g_1", CompanionTopic.SAVINGS_STEADY, "Reserve trajectory positive", "Consistent surplus retention strengthens net worth growth and lowers risk exposure.", "রিজার্ভ প্রবৃদ্ধি ইতিবাচক", "নিয়মিত উদ্বৃত্ত সঞ্চয় আপনার নিট সম্পদ বৃদ্ধি ও আর্থিক ঝুঁকি কমাতে সহায়তা করছে।"),
        CompanionLine("pro_bud_ok_1", CompanionTopic.BUDGET_ON_TRACK, "Spending within variance", "Current period burn rate tracks safely inside defined allocation limits.", "খরচ বাজেট সীমার মধ্যে", "চলতি সময়ের ব্যয়ের গতি নির্ধারিত বাজেট কাঠামোর ভেতরেই স্থিতিশীল রয়েছে।"),
        CompanionLine("pro_bud_t_1", CompanionTopic.BUDGET_TIGHT, "Utilization nearing threshold", "Budget utilization exceeded 75%. Prioritize fixed obligations and trim discretionary outflow.", "বাজেট ব্যবহার ৭৫%+ হয়েছে", "নির্ধারিত সীমার ৭৫%-এর বেশি ব্যবহৃত হয়েছে। অপ্রয়োজনীয় ব্যয় কমিয়ে অগ্রাধিকার পুনর্বিন্যাস করুন।"),
        CompanionLine("pro_bud_o_1", CompanionTopic.BUDGET_OVER, "Allocation variance detected", "Actual outflow surpassed the planned ceiling. Review category variance and rebalance cycle.", "বাজেট সীমা অতিক্রান্ত", "প্রকৃত ব্যয় পরিকল্পিত সীমা ছাড়িয়েছে। ক্যাটাগরি বিশ্লেষণ করে বাজেট পুনর্বিন্যাস করুন।"),
    )

    fun linesFor(
        topic: CompanionTopic,
        profile: com.zakiahasan.hisab.core.ExperienceProfile,
    ): List<CompanionLine> {
        val specialized = when (profile) {
            com.zakiahasan.hisab.core.ExperienceProfile.STUDENT -> studentLines.filter { it.topic == topic }
            com.zakiahasan.hisab.core.ExperienceProfile.PROFESSIONAL -> professionalLines.filter { it.topic == topic }
            com.zakiahasan.hisab.core.ExperienceProfile.PERSONAL -> emptyList()
        }
        return if (specialized.isNotEmpty()) specialized else lines.filter { it.topic == topic }
    }
}
