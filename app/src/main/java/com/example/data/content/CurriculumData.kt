package com.example.data.content

import com.example.data.model.CurriculumModule
import com.example.data.model.DiagnosticQuestion
import com.example.data.model.EnglishLevel
import com.example.data.model.GrammarLesson
import com.example.data.model.GrammarQuestion
import com.example.data.model.PracticeModuleInfo
import com.example.data.model.QuestionType
import com.example.data.model.VocabItem

object CurriculumData {

    val departments = listOf(
        "Computer",
        "Information Technology",
        "Mechanical",
        "Civil",
        "Electrical",
        "Electronics & Telecom",
        "Science & Humanities"
    )

    val semesters = listOf(
        "Semester 1", "Semester 2", "Semester 3", "Semester 4",
        "Semester 5", "Semester 6", "Semester 7", "Semester 8"
    )

    val programTypes = listOf("Diploma", "Engineering", "Other")
    val motherTongues = listOf("Marathi", "Hindi", "Other")
    val availableGoals = listOf(
        "Interviews",
        "Daily Speaking",
        "Group Discussions",
        "Presentations",
        "College Exams",
        "Basic English"
    )

    val languageOptions = listOf(
        "Marathi (70%)" to 70,
        "Marathi (40%)" to 40,
        "Hindi (70%)" to 70,
        "Hindi (40%)" to 40,
        "English Only (0%)" to 0
    )

    // Calibrated 15-question English Diagnostic Bank (Q1-Q15 matching spec)
    val diagnosticQuestions: List<DiagnosticQuestion> = listOf(
        DiagnosticQuestion(
            id = "q1", number = 1, difficulty = "Basic", category = "Vocabulary", skillKey = "vocabulary",
            prompt = "Choose the correct meaning of",
            highlightedWord = "Beautiful",
            options = listOf("Ugly", "Attractive", "Angry", "Difficult"),
            correctOptionIndex = 1
        ),
        DiagnosticQuestion(
            id = "q2", number = 2, difficulty = "Basic", category = "Common Words", skillKey = "vocabulary",
            prompt = "Which word means the opposite of",
            highlightedWord = "Arrive",
            options = listOf("Come", "Reach", "Depart", "Stay"),
            correctOptionIndex = 2
        ),
        DiagnosticQuestion(
            id = "q3", number = 3, difficulty = "Basic", category = "Sentence Formation", skillKey = "grammar",
            prompt = "Choose the correctly formed sentence:",
            options = listOf(
                "Go to college I every day.",
                "I go to college every day.",
                "Every day college go I.",
                "I every day go college to."
            ),
            correctOptionIndex = 1
        ),
        DiagnosticQuestion(
            id = "q4", number = 4, difficulty = "Basic", category = "Articles", skillKey = "grammar",
            prompt = "Fill in the blank: She is _____ honest engineer.",
            options = listOf("a", "an", "the", "no article"),
            correctOptionIndex = 1
        ),
        DiagnosticQuestion(
            id = "q5", number = 5, difficulty = "Basic", category = "Basic Grammar", skillKey = "grammar",
            prompt = "Fill in the blank: My friends _____ playing cricket now.",
            options = listOf("is", "am", "are", "be"),
            correctOptionIndex = 2
        ),
        DiagnosticQuestion(
            id = "q6", number = 6, difficulty = "Intermediate", category = "Tenses", skillKey = "grammar",
            prompt = "Fill in the blank: Yesterday, Rohan _____ his project report on time.",
            options = listOf("submit", "submits", "submitted", "submitting"),
            correctOptionIndex = 2
        ),
        DiagnosticQuestion(
            id = "q7", number = 7, difficulty = "Intermediate", category = "Prepositions", skillKey = "grammar",
            prompt = "Fill in the blank: The Pune train arrives _____ platform 3 at 8 AM.",
            options = listOf("in", "at", "by", "to"),
            correctOptionIndex = 1
        ),
        DiagnosticQuestion(
            id = "q8", number = 8, difficulty = "Intermediate", category = "Sentence Correction", skillKey = "grammar",
            prompt = "Choose the grammatically correct sentence:",
            options = listOf(
                "He don't likes coffee.",
                "He doesn't likes coffee.",
                "He doesn't like coffee.",
                "He not like coffee."
            ),
            correctOptionIndex = 2
        ),
        DiagnosticQuestion(
            id = "q9", number = 9, difficulty = "Intermediate", category = "Reading Comprehension", skillKey = "reading",
            prompt = "According to the passage, why does Priya practice 20 minutes daily?",
            passageOrAudioText = "Priya is a second-year Diploma student from Kolhapur. Every morning, she spends 20 minutes practicing English speaking and vocabulary on her phone so that she can speak confidently in campus interviews next semester.",
            options = listOf(
                "To change her college",
                "To speak confidently in campus interviews",
                "To teach English to her friends",
                "To pass a drawing exam"
            ),
            correctOptionIndex = 1,
            type = QuestionType.READING
        ),
        DiagnosticQuestion(
            id = "q10", number = 10, difficulty = "Intermediate", category = "Vocabulary", skillKey = "vocabulary",
            prompt = "Choose the best word: Good teamwork is _____ for completing a capstone project.",
            options = listOf("essential", "careless", "optional", "noisy"),
            correctOptionIndex = 0
        ),
        DiagnosticQuestion(
            id = "q11", number = 11, difficulty = "Advanced", category = "Advanced Grammar", skillKey = "grammar",
            prompt = "Fill in the blank: If I _____ enough time tomorrow, I will review the presentation slides.",
            options = listOf("had", "have", "will have", "having"),
            correctOptionIndex = 1
        ),
        DiagnosticQuestion(
            id = "q12", number = 12, difficulty = "Advanced", category = "Sentence Correction", skillKey = "grammar",
            prompt = "Identify the most professional correction:",
            options = listOf(
                "I am looking forward to meet you.",
                "I look forward to meeting you.",
                "I looking forward to meet you.",
                "I have look forward to meeting you."
            ),
            correctOptionIndex = 1
        ),
        DiagnosticQuestion(
            id = "q13", number = 13, difficulty = "Advanced", category = "Reading Comprehension", skillKey = "reading",
            prompt = "What is the main takeaway from this workplace email note?",
            passageOrAudioText = "Dear Team, due to server maintenance this Friday between 4 PM and 6 PM, please upload your final testing logs before 3 PM. Reach out immediately if you encounter any dependency blockers so we can resolve them before the weekend.",
            options = listOf(
                "Maintenance is cancelled this week.",
                "Team members should upload logs before 3 PM Friday.",
                "Everyone must stay late until 6 PM.",
                "Testing logs are no longer required."
            ),
            correctOptionIndex = 1,
            type = QuestionType.READING
        ),
        DiagnosticQuestion(
            id = "q14", number = 14, difficulty = "Advanced", category = "Listening Comprehension", skillKey = "listening",
            prompt = "Tap Listen to hear the announcement, then answer: Which platform should passengers go to?",
            passageOrAudioText = "Attention please. The Deccan Express to Pune, originally scheduled on platform two, will now depart from platform five at nine fifteen AM. We regret the inconvenience.",
            options = listOf("Platform 2", "Platform 5", "Platform 9", "Platform 1"),
            correctOptionIndex = 1,
            type = QuestionType.LISTENING
        ),
        DiagnosticQuestion(
            id = "q15", number = 15, difficulty = "Speaking", category = "Speaking Assessment", skillKey = "speaking",
            prompt = "Introduce yourself in 2–4 English sentences (your name, college, course, and one goal).",
            passageOrAudioText = "Example prompt: \"Hello, my name is... I study... I want to improve my English because...\"",
            options = emptyList(),
            correctOptionIndex = 0,
            type = QuestionType.SPEAKING
        )
    )

    val foundationModules: List<CurriculumModule> = listOf(
        CurriculumModule(1, "Myself and My Family", "Introductions & simple present", "Simple Present ('am / is / are')", "मराठीतील 'आहे/आहेत' ची इंग्रजी वाक्यरचना", "Family Introduction"),
        CurriculumModule(2, "My College and Classroom", "Campus vocabulary & polite phrases", "There is / There are", "वर्ग व कॉलेजमधील वस्तूंचे वर्णन", "College Classroom"),
        CurriculumModule(3, "My Daily Routine", "Morning to night habits", "Present Simple Verbs", "दररोजच्या सवयी इंग्रजीत सांगणे", "Daily Routine"),
        CurriculumModule(4, "Home and Hostel", "Rooms, objects & directions inside", "Prepositions of Place", "घरातील व हॉस्टेलमधील जागा दाखवणे", "Hostel Room Talk"),
        CurriculumModule(5, "Food and Canteen", "Ordering politely & preferences", "Countable & Uncountable Nouns", "कॅन्टीनमध्ये नम्रपणे ऑर्डर देणे", "College Canteen"),
        CurriculumModule(6, "Shopping and Money", "Prices, bargaining & numbers", "How much / How many", "किंमत विचारणे आणि खरेदीचा संवाद", "Market Shopping"),
        CurriculumModule(7, "Asking Questions", "Day 3 of 6 • 20 Minutes • Railway Station", "Wh- Questions (Where/When/Which)", "प्रश्न कसे विचारायचे (कोठे, कधी, कोणते)", "Railway Station"),
        CurriculumModule(8, "What Is Happening Now?", "Live actions & classroom scenes", "Present Continuous (is/are + -ing)", "सध्या चालू असलेली क्रिया सांगणे", "Campus Activity"),
        CurriculumModule(9, "Yesterday", "Past events & college experiences", "Simple Past Tense", "काल घडलेल्या गोष्टी इंग्रजीत सांगणे", "Yesterday's Story"),
        CurriculumModule(10, "Telling a Story", "Sequencing with first, then, finally", "Connectors & Past Verbs", "गोष्ट किंवा अनुभव क्रमाने सांगणे", "Weekend Experience"),
        CurriculumModule(11, "Travel and Directions", "Bus stand, train & city routes", "Imperatives & Direction Words", "रस्ता विचारणे आणि मार्गदर्शन करणे", "City Travel"),
        CurriculumModule(12, "Hobbies and Abilities", "Skills, sports & strengths", "Can / Cannot & Like + -ing", "तुमची कौशल्ये आणि आवड सांगणे", "Hobbies Chat"),
        CurriculumModule(13, "Plans and the Future", "Exams, holidays & career dreams", "Going to / Will", "भविष्यातील योजना व्यक्त करणे", "Future Plans"),
        CurriculumModule(14, "Polite English", "Requests, apologies & gratitude", "Could / Would / May I", "नम्र आणि आदरयुक्त इंग्रजी बोलणे", "Office Request"),
        CurriculumModule(15, "Revision and Final Test", "Full Level 1 speaking check", "Complete A1–A2 Review", "लेव्हल 1 पूर्ण उजळणी व चाचणी", "Level 1 Review")
    )

    val buildingModules: List<CurriculumModule> = listOf(
        CurriculumModule(1, "Experiences", "Talking about achievements", "Present Perfect Tense", "आयुष्यातील अनुभव सांगणे", "College Achievements"),
        CurriculumModule(2, "Comparing Things", "Products, courses & options", "Comparatives & Superlatives", "दोन गोष्टींची तुलना करणे", "Comparing Phones"),
        CurriculumModule(3, "Rules and Safety", "Lab & workshop instructions", "Must / Should / Have to", "नियम आणि सुरक्षिततेच्या सूचना", "Lab Safety"),
        CurriculumModule(4, "Describing Objects", "Shape, material & function", "Adjective Order", "वस्तूंचे स्पष्ट वर्णन करणे", "Gadget Demo"),
        CurriculumModule(5, "Manufacturing Processes", "Step-by-step industrial flow", "Passive Voice Basics", "प्रक्रिया टप्प्याटप्प्याने समजावणे", "Workshop Process"),
        CurriculumModule(6, "Incidents and Events", "Reporting issues clearly", "Past Continuous + Simple Past", "घटना किंवा अडचण स्पष्ट करणे", "Reporting Issue"),
        CurriculumModule(7, "Longer Sentences", "Connecting ideas smoothly", "Conjunctions (Because/Although)", "छोट्या वाक्यांना जोडणे", "Explaining Ideas"),
        CurriculumModule(8, "Instructions and Procedures", "How-to guides & manuals", "Sequence Markers", "अचूक सूचना देणे", "App Setup Guide"),
        CurriculumModule(9, "Reported Speech", "Sharing what someone said", "Direct to Indirect Speech", "दुसऱ्याचे बोलणे सांगणे", "Team Message"),
        CurriculumModule(10, "Cause and Effect", "Reasons & technical outcomes", "So / Therefore / Due to", "कारण आणि परिणाम दाखवणे", "Project Delay"),
        CurriculumModule(11, "Phone and Email English", "Formal calls & subject lines", "Professional Tone", "फोन व ईमेलद्वारे संवाद", "Email Follow-up"),
        CurriculumModule(12, "Group Discussion", "Agreeing & disagreeing politely", "GD Phrases", "गट चर्चेत सहभागी होणे", "Campus GD"),
        CurriculumModule(13, "Presentation Basics", "Opening, slides & closing", "Signposting Language", "आत्मविश्वासाने सादरीकरण", "Mini Presentation"),
        CurriculumModule(14, "Mini Projects", "Explaining your diploma project", "Project Narrative", "प्रोजेक्ट समजावून सांगणे", "Project Viva"),
        CurriculumModule(15, "Final Test", "Complete Level 2 evaluation", "B1 Readiness Check", "लेव्हल 2 अंतिम मूल्यमापन", "Level 2 Review")
    )

    val professionalModules: List<CurriculumModule> = listOf(
        CurriculumModule(1, "Professional Self Introduction", "Elevator pitch & confidence", "Structured Opening", "प्रभावी स्वतःची ओळख", "HR Opening"),
        CurriculumModule(2, "Projects and Internships", "Impact, tools & role", "Action Verbs & STAR Method", "प्रोजेक्ट व इंटर्नशिप वर्णन", "Internship Review"),
        CurriculumModule(3, "Technical Communication", "Explaining code & systems", "Clarity & Conciseness", "तांत्रिक विषय सोप्या भाषेत", "Technical Viva"),
        CurriculumModule(4, "Hypothetical Questions", "Problem solving scenarios", "Second & Third Conditionals", "काल्पनिक प्रश्नांची उत्तरे", "Scenario Interview"),
        CurriculumModule(5, "Group Discussions", "Leading & summarizing", "Persuasion Markers", "जीडीमध्ये नेतृत्व करणे", "Placement GD"),
        CurriculumModule(6, "Presenting Data", "Charts, metrics & trends", "Trend Vocabulary", "आकडेवारी व ग्राफ समजावणे", "Quarterly Report"),
        CurriculumModule(7, "Workplace Writing", "Reports, tickets & proposals", "Formal Register", "व्यावसायिक लेखन", "Status Report"),
        CurriculumModule(8, "Workplace Communication", "Standups & manager updates", "Agile Status Updates", "ऑफिस मीटिंग संवाद", "Daily Standup"),
        CurriculumModule(9, "Online Interviews", "Camera clarity & pacing", "Virtual Etiquette", "ऑनलाइन मुलाखत सराव", "Video Interview"),
        CurriculumModule(10, "HR Interviews", "Strengths, goals & culture fit", "Behavioral Answers", "एचआर मुलाखतीची तयारी", "HR Interview"),
        CurriculumModule(11, "Technical Interviews", "Trade-offs & debugging talk", "Reasoning Aloud", "तांत्रिक मुलाखत सराव", "Tech Interview"),
        CurriculumModule(12, "Debate and Opinion", "Counter-arguments politely", "Diplomatic Disagreement", "तर्कसंगत मत मांडणे", "Panel Debate"),
        CurriculumModule(13, "Customer Communication", "Handling queries & empathy", "Client Service English", "ग्राहकांशी व्यावसायिक संवाद", "Client Call"),
        CurriculumModule(14, "Capstone Project", "End-to-end pitch delivery", "Executive Summary", "अंतिम कॅपस्टोन सादरीकरण", "Final Pitch"),
        CurriculumModule(15, "Final Certification", "Comprehensive B2 readiness", "Mock Placement Panel", "प्रमाणपत्र चाचणी", "Placement Panel")
    )

    fun modulesForLevel(level: EnglishLevel): List<CurriculumModule> = when (level) {
        EnglishLevel.BUILDING -> buildingModules
        EnglishLevel.PROFESSIONAL -> professionalModules
        else -> foundationModules
    }

    val vocabularyBank: List<VocabItem> = listOf(
        VocabItem(
            id = "station",
            word = "Station",
            phonetic = "/ˈsteɪ.ʃən/",
            marathiMeaning = "रेल्वे स्थानक / स्थानक",
            hindiMeaning = "रेलवे स्टेशन",
            exampleSentence = "The train arrives at the railway station at 8 AM.",
            usesStationArt = true
        ),
        VocabItem(
            id = "platform",
            word = "Platform",
            phonetic = "/ˈplæt.fɔːm/",
            marathiMeaning = "फलाट / प्लॅटफॉर्म",
            hindiMeaning = "प्लेटफ़ॉर्म",
            exampleSentence = "Excuse me, which platform does the Pune train arrive on?"
        ),
        VocabItem(
            id = "schedule",
            word = "Schedule",
            phonetic = "/ˈʃed.juːl/",
            marathiMeaning = "वेळापत्रक",
            hindiMeaning = "समय-सारणी",
            exampleSentence = "Please check the timetable to confirm the bus schedule."
        ),
        VocabItem(
            id = "confident",
            word = "Confident",
            phonetic = "/ˈkɒn.fɪ.dənt/",
            marathiMeaning = "आत्मविश्वासपूर्ण",
            hindiMeaning = "आत्मविश्वासी",
            exampleSentence = "Daily speaking practice makes you confident in interviews."
        ),
        VocabItem(
            id = "opportunity",
            word = "Opportunity",
            phonetic = "/ˌɒp.əˈtjuː.nə.ti/",
            marathiMeaning = "संधी",
            hindiMeaning = "अवसर",
            exampleSentence = "This internship is a great opportunity to learn teamwork."
        )
    )

    val dailyWarmupQuiz: List<GrammarQuestion> = listOf(
        GrammarQuestion(
            question = "Which question is the most polite at a station?",
            options = listOf(
                "Tell me platform fast.",
                "Excuse me, which platform does the train stop at?",
                "Where train?"
            ),
            correctIndex = 1,
            explanation = "Starting with 'Excuse me' and using 'which platform does...' sounds polite and clear."
        ),
        GrammarQuestion(
            question = "Choose the right word: What _____ does the bus leave?",
            options = listOf("time", "place", "color"),
            correctIndex = 0,
            explanation = "Use 'What time' when asking about schedules."
        ),
        GrammarQuestion(
            question = "Pick the correct preposition: The train arrives _____ 8:15 AM.",
            options = listOf("in", "at", "on"),
            correctIndex = 1,
            explanation = "Always use 'at' for exact clock times."
        )
    )

    val dailyGrammarLesson = GrammarLesson(
        title = "Asking Polite Wh- Questions",
        ruleSummary = "Use Wh- word (Where, When, Which, What) + helping verb (do / does / is) + subject + main verb.",
        marathiComparison = "मराठीत आपण 'पुणे ट्रेन कोणत्या फलाटावर येते?' असे म्हणतो. इंग्रजीत मदत करणारे क्रियापद (does) आधी येते: 'Which platform does the Pune train arrive on?'",
        examples = listOf(
            "Where does the bus stop?",
            "When does the lecture start?",
            "Excuse me, which platform goes to Mumbai?",
            "Could you tell me the ticket price?"
        ),
        quiz = listOf(
            GrammarQuestion(
                question = "_____ does the library open tomorrow?",
                options = listOf("When", "Who", "Which"),
                correctIndex = 0,
                explanation = "'When' asks about time or schedule."
            ),
            GrammarQuestion(
                question = "Choose the correct order:",
                options = listOf(
                    "Where the canteen is?",
                    "Where is the canteen?",
                    "Is where the canteen?"
                ),
                correctIndex = 1,
                explanation = "Put the verb 'is' right after 'Where'."
            ),
            GrammarQuestion(
                question = "Which phrase makes a request polite?",
                options = listOf("Give me", "Excuse me, could you", "Tell now"),
                correctIndex = 1,
                explanation = "'Excuse me, could you' is polite and professional."
            )
        )
    )

    val dailyReadingPassage =
        "Rohan arrived at Ichalkaranji bus stand ten minutes early. He walked up to the enquiry counter and politely asked, \"Excuse me, which platform does the express bus to Pune leave from?\" The clerk smiled and replied, \"Platform four, right next to the ticket window. It departs at 7:30 AM.\""

    val speakingScenarios: List<PracticeModuleInfo> = listOf(
        PracticeModuleInfo(
            id = "railway",
            title = "Railway Station",
            subtitle = "Ask about platform, train timing & ticket fare",
            scenarioPrompt = "Imagine you are at a railway station counter in Maharashtra. You need to ask where the Pune train stops, its departure time, and ticket price.",
            badge = "Daily Life"
        ),
        PracticeModuleInfo(
            id = "interview",
            title = "HR Interview",
            subtitle = "Practice confident self-introduction & goals",
            scenarioPrompt = "You are an HR interviewer for a junior engineering role. Ask concise interview questions one at a time and coach me gently.",
            badge = "Career"
        ),
        PracticeModuleInfo(
            id = "viva",
            title = "College Viva",
            subtitle = "Explain your diploma/engineering project clearly",
            scenarioPrompt = "You are a supportive college professor conducting a short project viva. Ask me to explain my project idea, tools, and challenges.",
            badge = "Academic"
        ),
        PracticeModuleInfo(
            id = "gd",
            title = "Group Discussion",
            subtitle = "Express opinions politely on tech & campus topics",
            scenarioPrompt = "Let's practice a Group Discussion on 'Will AI help college students learn faster?'. Prompt me to share one opinion and respond constructively.",
            badge = "Speaking"
        ),
        PracticeModuleInfo(
            id = "canteen",
            title = "Food & Canteen",
            subtitle = "Order breakfast & chat with classmates",
            scenarioPrompt = "You are running a busy college canteen counter. Help me practice ordering politely and asking about menu prices.",
            badge = "Foundation"
        ),
        PracticeModuleInfo(
            id = "email",
            title = "Writing & Email Lab",
            subtitle = "Draft polite emails & internship applications",
            scenarioPrompt = "Act as my professional writing coach. Help me draft a short polite email to my HOD requesting leave for a technical workshop.",
            badge = "Writing"
        )
    )

    val practiceHubModules: List<PracticeModuleInfo> = listOf(
        PracticeModuleInfo("vocab", "Vocabulary Builder", "Marathi meaning + TTS + Repeat", "vocab", "Step 2"),
        PracticeModuleInfo("grammar", "Grammar Builder", "Rules with Marathi comparison", "grammar", "Step 4"),
        PracticeModuleInfo("listening", "Listening & Pronunciation", "Audio prompts + speech check", "railway", "Audio"),
        PracticeModuleInfo("describe", "Picture & Video Description", "Describe scenes for AI feedback", "viva", "AI"),
        PracticeModuleInfo("roleplay", "Role Play", "Station, hostel & office chats", "canteen", "Live"),
        PracticeModuleInfo("challenge", "Daily Speaking Challenge", "2-minute fluency drill", "gd", "Streak"),
        PracticeModuleInfo("writing", "Real-World Writing", "Emails, messages & reports", "email", "Pro"),
        PracticeModuleInfo("interview_gd", "AI Interview & GD Capstone", "Campus placement readiness", "interview", "Capstone")
    )
}
