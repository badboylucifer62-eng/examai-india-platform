package com.example.data

import com.example.model.CurrentAffairsItem
import com.example.model.ExamCatalogItem
import com.example.model.MockTestItem
import com.example.model.NotificationItem
import com.example.model.QuestionItem
import com.example.model.StudyMaterialItem

object CurriculumCatalog {

    val allSubjects = listOf(
        "General Knowledge",
        "General Studies",
        "Indian History",
        "Indian Polity",
        "Indian Geography",
        "Indian Economy",
        "General Science",
        "Mathematics",
        "Reasoning Ability",
        "English Language",
        "Computer Knowledge",
        "Current Affairs"
    )

    val currentAffairsCategories = listOf(
        "All",
        "National News",
        "International News",
        "Government Schemes",
        "Economy & Banking",
        "Science & Technology",
        "Appointments",
        "Awards & Sports"
    )

    val notificationCategories = listOf(
        "All",
        "Recruitment",
        "Admit Card",
        "Exam Schedule",
        "Result & Answer Key"
    )

    val examNames = listOf(
        "UPSC Civil Services",
        "SSC CGL / CHSL / MTS",
        "Banking (IBPS / SBI)",
        "Railway (RRB NTPC / Group D)",
        "State PSC (APPSC / TSPSC)",
        "Police Constable & SI",
        "Defence (NDA / CDS / AFCAT)",
        "Teaching (CTET / TET)"
    )

    val exams: List<ExamCatalogItem> = listOf(
        ExamCatalogItem(
            id = "exam_upsc_cse",
            title = "UPSC Civil Services (CSE)",
            category = "UPSC Civil Services",
            conductingBody = "Union Public Service Commission",
            stages = "Prelims (Objective) • Mains (Written) • Personality Test",
            negativeMarkingDesc = "+2.00 / -0.66 (1/3rd negative marking in Prelims GS)",
            positiveMarks = 2.0,
            negativeMarks = 0.66,
            officialUrl = "https://upsc.gov.in"
        ),
        ExamCatalogItem(
            id = "exam_ssc_cgl",
            title = "SSC CGL, CHSL & MTS",
            category = "SSC",
            conductingBody = "Staff Selection Commission",
            stages = "Tier-I (CBT) • Tier-II (CBT & Skill/DEST)",
            negativeMarkingDesc = "+2.00 / -0.50 per wrong answer in Tier-I",
            positiveMarks = 2.0,
            negativeMarks = 0.5,
            officialUrl = "https://ssc.gov.in"
        ),
        ExamCatalogItem(
            id = "exam_banking_ibps_sbi",
            title = "IBPS & SBI PO / Clerk",
            category = "Banking",
            conductingBody = "IBPS & State Bank of India",
            stages = "Prelims • Mains • Interview (for PO)",
            negativeMarkingDesc = "+1.00 / -0.25 (1/4th penalty per wrong answer)",
            positiveMarks = 1.0,
            negativeMarks = 0.25,
            officialUrl = "https://www.ibps.in"
        ),
        ExamCatalogItem(
            id = "exam_rrb_ntpc",
            title = "RRB NTPC & Group D",
            category = "Railways",
            conductingBody = "Railway Recruitment Boards",
            stages = "CBT-1 • CBT-2 • CBAT/Typing • Document Verification",
            negativeMarkingDesc = "+1.00 / -0.33 (1/3rd negative marking)",
            positiveMarks = 1.0,
            negativeMarks = 0.33,
            officialUrl = "https://www.rrbcdg.gov.in"
        ),
        ExamCatalogItem(
            id = "exam_state_psc",
            title = "APPSC & TSPSC Group Services",
            category = "State PSC",
            conductingBody = "APPSC & TSPSC",
            stages = "Screening Test / Prelims • Mains • Verification",
            negativeMarkingDesc = "+1.00 / -0.33 (as per respective Group notification)",
            positiveMarks = 1.0,
            negativeMarks = 0.33,
            officialUrl = "https://psc.ap.gov.in"
        ),
        ExamCatalogItem(
            id = "exam_police",
            title = "Police Constable & Sub-Inspector (SI)",
            category = "Police",
            conductingBody = "State Police Recruitment Boards (SLPRB / SSC CPO)",
            stages = "Prelims Written • Physical Measurement & Efficiency Test • Mains",
            negativeMarkingDesc = "+1.00 / -0.25 (varies by state board)",
            positiveMarks = 1.0,
            negativeMarks = 0.25,
            officialUrl = "https://slprb.ap.gov.in"
        ),
        ExamCatalogItem(
            id = "exam_defence",
            title = "Defence: NDA, CDS & AFCAT",
            category = "Defence",
            conductingBody = "UPSC (NDA/CDS) & Indian Air Force (AFCAT)",
            stages = "Written Examination • SSB Interview • Medical Examination",
            negativeMarkingDesc = "1/3rd negative marking (UPSC NDA/CDS); +3/-1 in AFCAT",
            positiveMarks = 1.0,
            negativeMarks = 0.33,
            officialUrl = "https://joinindianarmy.nic.in"
        ),
        ExamCatalogItem(
            id = "exam_teaching_ctet",
            title = "Teaching: CTET & State TET",
            category = "Teaching",
            conductingBody = "Central Board of Secondary Education (CBSE)",
            stages = "Paper-I (Classes I–V) & Paper-II (Classes VI–VIII)",
            negativeMarkingDesc = "+1.00 / 0.00 (No negative marking in CTET)",
            positiveMarks = 1.0,
            negativeMarks = 0.0,
            officialUrl = "https://ctet.nic.in"
        )
    )

    val studyMaterials: List<StudyMaterialItem> = listOf(
        StudyMaterialItem(
            id = "mat_gk_1",
            subject = "General Knowledge",
            chapterTitle = "National Symbols, Honours & Constitutional Bodies",
            summary = "Essential static GK on India's national emblems, Bharat Ratna & Padma awards, and statutory institutions.",
            keyNotes = "• National Motto: 'Satyameva Jayate' from Mundaka Upanishad.\n• National Flag ratio: 3:2 (width to length), 24-spoke Navy Blue Dharma Chakra.\n• Election Commission of India (Art. 324), CAG (Art. 148), UPSC (Art. 315).\n• Bharat Ratna is India's highest civilian honour, instituted in 1954.",
            exampleProblem = "Question: Which Upanishad contains the national motto 'Satyameva Jayate'?\nSolution: Mundaka Upanishad (Devanagari script below the Lion Capital of Ashoka at Sarnath).",
            practiceQuestion = "Which Article of the Indian Constitution establishes the Comptroller and Auditor General (CAG) of India?",
            practiceOptions = listOf("Article 124", "Article 148", "Article 280", "Article 324"),
            practiceCorrectIndex = 1,
            practiceExplanation = "Article 148 provides for an independent office of the Comptroller and Auditor General (CAG) of India."
        ),
        StudyMaterialItem(
            id = "mat_gk_2",
            subject = "General Knowledge",
            chapterTitle = "International Organizations & Headquarters",
            summary = "High-yield reference of UN agencies, Bretton Woods institutions, BRICS, ASEAN, and G20.",
            keyNotes = "• United Nations HQ: New York (1945).\n• IMF & World Bank HQ: Washington, D.C.\n• WHO, WTO, ILO HQ: Geneva, Switzerland.\n• UNESCO HQ: Paris; International Court of Justice: The Hague.\n• International Solar Alliance (ISA) HQ: Gurugram, India.",
            exampleProblem = "Question: Where is the headquarters of the International Solar Alliance (ISA) located?\nSolution: Gurugram, Haryana, India (launched jointly by India and France at COP21 in 2015).",
            practiceQuestion = "Where is the headquarters of the World Trade Organization (WTO) situated?",
            practiceOptions = listOf("Vienna", "Paris", "Geneva", "London"),
            practiceCorrectIndex = 2,
            practiceExplanation = "WTO is headquartered in Geneva, Switzerland, and was established on 1 January 1995."
        ),
        StudyMaterialItem(
            id = "mat_gs_1",
            subject = "General Studies",
            chapterTitle = "Indian Art, Culture & Classical Dances",
            summary = "Overview of Sangeet Natak Akademi recognized classical dances, temple architecture, and UNESCO sites.",
            keyNotes = "• 8 Classical Dances: Bharatanatyam (TN), Kathak (North), Kathakali & Mohiniyattam (Kerala), Kuchipudi (AP), Odissi (Odisha), Manipuri (Manipur), Sattriya (Assam).\n• Temple Styles: Nagara (North), Dravida (South), Vesara (Deccan).\n• Ajanta & Ellora caves are in Maharashtra.",
            exampleProblem = "Question: Identify the classical dance form native to Andhra Pradesh.\nSolution: Kuchipudi (originated in Krishna district of Andhra Pradesh).",
            practiceQuestion = "Sattriya classical dance belongs to which Indian state?",
            practiceOptions = listOf("Manipur", "Assam", "Odisha", "Tripura"),
            practiceCorrectIndex = 1,
            practiceExplanation = "Sattriya was introduced in the 15th century by Vaishnava saint Srimanta Sankardev in Assam."
        ),
        StudyMaterialItem(
            id = "mat_gs_2",
            subject = "General Studies",
            chapterTitle = "Environment, Ecology & Biodiversity Hotspots",
            summary = "Protected areas, Ramsar wetlands, Wildlife Protection Act 1972, and biodiversity hotspots in India.",
            keyNotes = "• 4 Biodiversity Hotspots in India: Himalaya, Indo-Burma, Western Ghats & Sri Lanka, Sundaland (Nicobar).\n• Project Tiger launched in 1973 (Jim Corbett was the first National Park, 1936).\n• Ramsar Convention (1971) focuses on conservation of wetlands.",
            exampleProblem = "Question: Which was India's first National Park?\nSolution: Hailey National Park (now Jim Corbett National Park, Uttarakhand), established in 1936.",
            practiceQuestion = "In which year was Project Tiger launched in India?",
            practiceOptions = listOf("1972", "1973", "1980", "1986"),
            practiceCorrectIndex = 1,
            practiceExplanation = "Project Tiger was launched on 1 April 1973 to protect the Royal Bengal Tiger and its habitat."
        ),
        StudyMaterialItem(
            id = "mat_hist_1",
            subject = "Indian History",
            chapterTitle = "Indus Valley Civilization & Vedic Period",
            summary = "Town planning, major Harappan sites, and transition from Rigvedic to Later Vedic society.",
            keyNotes = "• Harappa (Ravi river, Daya Ram Sahni 1921) & Mohenjo-daro (Indus, R.D. Banerji 1922).\n• Lothal (Gujarat): famous dockyard.\n• Dholavira (Gujarat): 3-tier town planning & water reservoirs (UNESCO site).\n• Rigveda has 10 Mandalas and 1,028 hymns; Gayatri Mantra is in Mandala 3.",
            exampleProblem = "Question: Which Harappan site is famous for an ancient artificial dockyard?\nSolution: Lothal, situated near the Bhogava river in Gujarat.",
            practiceQuestion = "The 'Great Bath' was excavated at which Indus Valley Civilization site?",
            practiceOptions = listOf("Harappa", "Lothal", "Mohenjo-daro", "Kalibangan"),
            practiceCorrectIndex = 2,
            practiceExplanation = "The Great Bath is one of the best-known structures at Mohenjo-daro in present-day Sindh."
        ),
        StudyMaterialItem(
            id = "mat_hist_2",
            subject = "Indian History",
            chapterTitle = "Indian National Movement (1885–1947)",
            summary = "Key phases from INC formation, Swadeshi, Non-Cooperation, Civil Disobedience to Quit India.",
            keyNotes = "• INC founded in Dec 1885 in Bombay; first president W.C. Bonnerjee.\n• Partition of Bengal (1905) sparked Swadeshi Movement.\n• Champaran Satyagraha (1917): Gandhi's first Satyagraha in India.\n• Dandi Salt March: 12 March – 6 April 1930.\n• Quit India Resolution: 8 August 1942 ('Do or Die').",
            exampleProblem = "Question: Where did Mahatma Gandhi launch his first Satyagraha in India?\nSolution: Champaran (Bihar) in 1917 against the Tinkathia indigo plantation system.",
            practiceQuestion = "Who presided over the Lahore Session (1929) of the Indian National Congress where 'Purna Swaraj' was declared?",
            practiceOptions = listOf("Motilal Nehru", "Jawaharlal Nehru", "Subhas Chandra Bose", "Vallabhbhai Patel"),
            practiceCorrectIndex = 1,
            practiceExplanation = "Jawaharlal Nehru presided over the December 1929 Lahore Session, which adopted the Purna Swaraj resolution."
        ),
        StudyMaterialItem(
            id = "mat_polity_1",
            subject = "Indian Polity",
            chapterTitle = "Preamble, Fundamental Rights & DPSP",
            summary = "Core constitutional philosophy, Articles 12–35 (Fundamental Rights), and Articles 36–51 (DPSP).",
            keyNotes = "• 42nd Amendment (1976) added 'Socialist', 'Secular', and 'Integrity' to the Preamble.\n• 6 Fundamental Rights: Equality (14–18), Freedom (19–22), Against Exploitation (23–24), Religion (25–28), Cultural & Educational (29–30), Constitutional Remedies (32).\n• Right to Property moved to Art. 300A (Legal Right) by 44th Amendment (1978).",
            exampleProblem = "Question: Which writs can the Supreme Court issue under Article 32?\nSolution: Habeas Corpus, Mandamus, Prohibition, Certiorari, and Quo-Warranto.",
            practiceQuestion = "Which Constitutional Amendment added Fundamental Duties (Article 51A) to the Constitution of India?",
            practiceOptions = listOf("24th Amendment", "42nd Amendment", "44th Amendment", "86th Amendment"),
            practiceCorrectIndex = 1,
            practiceExplanation = "Based on the Swaran Singh Committee recommendations, the 42nd Constitutional Amendment Act (1976) inserted Part IV-A (Article 51A)."
        ),
        StudyMaterialItem(
            id = "mat_polity_2",
            subject = "Indian Polity",
            chapterTitle = "Parliament, President & Panchayati Raj",
            summary = "Union legislature procedures, Money Bills, Ordinance power, and 73rd/74th Amendments.",
            keyNotes = "• Parliament consists of President, Lok Sabha (Lower House), and Rajya Sabha (Upper House).\n• Money Bill (Art. 110) can only be introduced in Lok Sabha with prior Presidential recommendation.\n• President's Ordinance Power: Art. 123; Governor's: Art. 213.\n• 73rd Amendment (1992): 11th Schedule, 29 subjects for Panchayats.",
            exampleProblem = "Question: Who certifies whether a bill is a Money Bill or not?\nSolution: The Speaker of the Lok Sabha (decision is final under Article 110(3)).",
            practiceQuestion = "Joint sitting of both Houses of Parliament is presided over by whom?",
            practiceOptions = listOf("President of India", "Vice-President", "Speaker of Lok Sabha", "Prime Minister"),
            practiceCorrectIndex = 2,
            practiceExplanation = "Under Article 118(4), the Speaker of the Lok Sabha presides over a joint sitting of the two Houses."
        ),
        StudyMaterialItem(
            id = "mat_geo_1",
            subject = "Indian Geography",
            chapterTitle = "Physiographic Divisions & Himalayan Ranges",
            summary = "India's latitudinal extent, Tropic of Cancer states, Himalayas, Peninsular Plateau, and Coastal Plains.",
            keyNotes = "• Tropic of Cancer (23°30'N) passes through 8 states: GJ, RJ, MP, CG, JH, WB, TR, MZ.\n• IST (82°30'E) passes through Mirzapur (UP) across 5 states.\n• Western Ghats (Sahyadri) highest peak: Anamudi (Kerala, 2,695 m).\n• Eastern & Western Ghats meet at the Nilgiri Hills.",
            exampleProblem = "Question: How many Indian states does the Tropic of Cancer pass through?\nSolution: 8 states (Gujarat, Rajasthan, Madhya Pradesh, Chhattisgarh, Jharkhand, West Bengal, Tripura, Mizoram).",
            practiceQuestion = "Which is the highest peak of Peninsular India?",
            practiceOptions = listOf("Doddabetta", "Anamudi", "Mahendragiri", "Guru Shikhar"),
            practiceCorrectIndex = 1,
            practiceExplanation = "Anamudi (2,695 metres) in Kerala's Anaimalai Hills is the highest peak in Peninsular India."
        ),
        StudyMaterialItem(
            id = "mat_geo_2",
            subject = "Indian Geography",
            chapterTitle = "Indian River Systems & Monsoon Mechanism",
            summary = "Himalayan vs Peninsular rivers, west-flowing rivers, and Southwest/Northeast Monsoon patterns.",
            keyNotes = "• Ganga originates as Bhagirathi from Gangotri Glacier; meets Alaknanda at Devprayag.\n• Godavari (Dakshin Ganga) originates at Trimbakeshwar (Maharashtra).\n• Major West-flowing rivers into Arabian Sea: Narmada, Tapi, Mahi, Sabarmati, Periyar.\n• Tamil Nadu receives majority rainfall from Northeast Monsoon (Oct–Dec).",
            exampleProblem = "Question: Which river is known as 'Dakshin Ganga'?\nSolution: The Godavari River, India's second-longest river after the Ganga.",
            practiceQuestion = "Narmada and Tapi rivers flow through rift valleys into which water body?",
            practiceOptions = listOf("Bay of Bengal", "Arabian Sea", "Indian Ocean directly", "Palk Strait"),
            practiceCorrectIndex = 1,
            practiceExplanation = "Unlike most peninsular rivers that flow east, Narmada and Tapi flow westward through rift valleys into the Arabian Sea."
        ),
        StudyMaterialItem(
            id = "mat_econ_1",
            subject = "Indian Economy",
            chapterTitle = "RBI Monetary Policy & Banking Instruments",
            summary = "Repo, Reverse Repo, CRR, SLR, MSF, and Monetary Policy Committee (MPC) structure.",
            keyNotes = "• CRR (Cash Reserve Ratio): cash banks keep with RBI (earns no interest).\n• SLR (Statutory Liquidity Ratio): liquid assets (cash/gold/G-Secs) banks hold themselves.\n• Repo Rate: rate at which RBI lends short-term funds to commercial banks against securities.\n• MPC has 6 members (3 RBI + 3 Govt appointees); chaired by RBI Governor.",
            exampleProblem = "Question: To curb high inflation, what action does RBI typically take with Repo Rate?\nSolution: RBI increases the Repo Rate to make borrowing costlier and absorb excess liquidity.",
            practiceQuestion = "Under the RBI Monetary Policy Framework, who chairs the 6-member Monetary Policy Committee (MPC)?",
            practiceOptions = listOf("Union Finance Minister", "Governor of RBI", "Chief Economic Adviser", "SEBI Chairperson"),
            practiceCorrectIndex = 1,
            practiceExplanation = "The Governor of the Reserve Bank of India is the ex-officio Chairperson of the MPC."
        ),
        StudyMaterialItem(
            id = "mat_econ_2",
            subject = "Indian Economy",
            chapterTitle = "Union Budget, Fiscal Deficit & GST",
            summary = "Revenue vs Capital receipts/expenditure, FRBM Act targets, Finance Commission, and GST Council.",
            keyNotes = "• Annual Financial Statement is mentioned under Article 112 of the Constitution.\n• Fiscal Deficit = Total Expenditure - Total Receipts (excluding borrowings).\n• GST came into force on 1 July 2017 via the 101st Constitutional Amendment Act.\n• GST Council (Art. 279A) is chaired by the Union Finance Minister.",
            exampleProblem = "Question: Which Constitutional Article refers to the Union Budget as the 'Annual Financial Statement'?\nSolution: Article 112.",
            practiceQuestion = "Which Constitutional Amendment Act introduced the Goods and Services Tax (GST) in India?",
            practiceOptions = listOf("99th Amendment", "100th Amendment", "101st Amendment", "102nd Amendment"),
            practiceCorrectIndex = 2,
            practiceExplanation = "The 101st Constitutional Amendment Act, 2016 enabled the rollout of GST on 1 July 2017."
        ),
        StudyMaterialItem(
            id = "mat_sci_1",
            subject = "General Science",
            chapterTitle = "Human Physiology, Vitamins & Diseases",
            summary = "Vitamins, deficiency disorders, blood components, and endocrine glands frequently tested in SSC/RRB/UPSC.",
            keyNotes = "• Fat-soluble vitamins: A, D, E, K. Water-soluble: B-complex and C.\n• Vitamin C (Ascorbic acid) deficiency -> Scurvy; Vitamin D -> Rickets.\n• Universal Blood Donor: O negative; Universal Recipient: AB positive.\n• Insulin is secreted by Beta cells of Islets of Langerhans in the Pancreas.",
            exampleProblem = "Question: Which gland acts as both an exocrine and endocrine gland?\nSolution: The Pancreas (secretes digestive enzymes as well as hormones like insulin and glucagon).",
            practiceQuestion = "Deficiency of Vitamin B1 (Thiamine) causes which disease?",
            practiceOptions = listOf("Pellagra", "Beriberi", "Rickets", "Night Blindness"),
            practiceCorrectIndex = 1,
            practiceExplanation = "Vitamin B1 (Thiamine) deficiency leads to Beriberi, affecting the nervous and cardiovascular systems."
        ),
        StudyMaterialItem(
            id = "mat_sci_2",
            subject = "General Science",
            chapterTitle = "Optics, Electricity & Everyday Chemistry",
            summary = "Mirrors & lenses, Ohm's law, pH scale, common chemical compounds, and alloys.",
            keyNotes = "• Concave mirror: headlights, shaving mirrors, dentists. Convex mirror: rear-view mirrors.\n• Power of lens P = 1 / f(metres), unit: Dioptre.\n• pH < 7 acidic, pH = 7 neutral, pH > 7 basic.\n• Brass = Copper + Zinc; Bronze = Copper + Tin; Plaster of Paris = CaSO4·½H2O.",
            exampleProblem = "Question: Why are convex mirrors used as rear-view mirrors in vehicles?\nSolution: They always form erect, diminished images and provide a wider field of view.",
            practiceQuestion = "What is the SI unit of electrical resistance?",
            practiceOptions = listOf("Ampere", "Volt", "Ohm", "Watt"),
            practiceCorrectIndex = 2,
            practiceExplanation = "Electrical resistance is measured in Ohms (Ω), defined by Ohm's Law R = V / I."
        ),
        StudyMaterialItem(
            id = "mat_math_1",
            subject = "Mathematics",
            chapterTitle = "Percentages, Profit & Loss, Ratio Shortcuts",
            summary = "Fraction-percentage equivalents, successive percentage change, and markup/discount formulas.",
            keyNotes = "• 1/6 = 16.67%, 1/7 = 14.28%, 1/8 = 12.5%, 1/9 = 11.11%, 1/12 = 8.33%.\n• Successive % change of a% and b%: a + b + (ab)/100.\n• Profit% = (Profit / CP) × 100; Discount% = (Discount / MP) × 100.\n• CP : MP = (100 - D%) : (100 + P%).",
            exampleProblem = "Example: A shopkeeper marks goods 25% above CP and gives a 10% discount. Find net profit%.\nSolution: 25 - 10 + (25 × -10)/100 = 15 - 2.5 = 12.5% profit.",
            practiceQuestion = "If the price of sugar increases by 25%, by what percentage must a household reduce consumption so expenditure remains unchanged?",
            practiceOptions = listOf("15%", "20%", "25%", "30%"),
            practiceCorrectIndex = 1,
            practiceExplanation = "Reduction% = [25 / (100 + 25)] × 100 = (25/125) × 100 = 20%."
        ),
        StudyMaterialItem(
            id = "mat_math_2",
            subject = "Mathematics",
            chapterTitle = "Time & Work, Speed, Distance & Average",
            summary = "LCM efficiency method for Time & Work, relative speed, and trains/boats concepts.",
            keyNotes = "• Efficiency is inversely proportional to time taken.\n• Average Speed for equal distances at x & y km/h = 2xy / (x + y).\n• Convert km/h to m/s: multiply by 5/18. Convert m/s to km/h: multiply by 18/5.\n• Boat downstream = u + v; upstream = u - v.",
            exampleProblem = "Example: A finishes a work in 12 days and B in 15 days. Together in how many days?\nSolution: LCM(12,15)=60 units. A=5/day, B=4/day. Together = 60/(5+4) = 60/9 = 6⅔ days.",
            practiceQuestion = "A train 150 m long passes a pole in 10 seconds. What is its speed in km/h?",
            practiceOptions = listOf("45 km/h", "54 km/h", "60 km/h", "72 km/h"),
            practiceCorrectIndex = 1,
            practiceExplanation = "Speed = 150 / 10 = 15 m/s. In km/h = 15 × (18/5) = 54 km/h."
        ),
        StudyMaterialItem(
            id = "mat_reas_1",
            subject = "Reasoning Ability",
            chapterTitle = "Syllogisms, Seating Arrangement & Blood Relations",
            summary = "Venn diagram rules for 'All/Some/No', circular/linear seating, and family tree symbols.",
            keyNotes = "• 'Some A are B' does NOT guarantee 'All A are B'.\n• 'Either-Or' complementary pair requires: same elements, both conclusions individually false, and one positive + one negative ('Some + No' or 'All + Some not').\n• Always fix definite clues first in seating puzzles before branching.",
            exampleProblem = "Example: Pointing to a man, Priya said, 'His mother is the only daughter of my mother.' How is Priya related to the man?\nSolution: Only daughter of Priya's mother = Priya herself. So Priya is the man's mother.",
            practiceQuestion = "Statements: All pens are books. All books are pencils. Conclusion I: All pens are pencils. Conclusion II: Some pencils are pens.",
            practiceOptions = listOf("Only I follows", "Only II follows", "Both I and II follow", "Neither follows"),
            practiceCorrectIndex = 2,
            practiceExplanation = "Since Pens ⊂ Books ⊂ Pencils, both 'All pens are pencils' and 'Some pencils are pens' follow."
        ),
        StudyMaterialItem(
            id = "mat_reas_2",
            subject = "Reasoning Ability",
            chapterTitle = "Coding-Decoding, Number Series & Directions",
            summary = "EJOTY positional values (5,10,15,20,25), opposite letter pairs, and Pythagoras direction trips.",
            keyNotes = "• EJOTY positions: E=5, J=10, O=15, T=20, Y=25.\n• Opposite letters sum to 27 (A-Z, B-Y, C-X, ..., M-N).\n• Common series patterns: prime squares, n²±n, n³±1, alternating differences.\n• Shortest distance = √(Δx² + Δy²).",
            exampleProblem = "Example: A walks 3 km North, turns East and walks 4 km. Distance from start?\nSolution: √(3² + 4²) = √25 = 5 km (North-East).",
            practiceQuestion = "Find the missing term in the series: 6, 12, 20, 30, 42, ?",
            practiceOptions = listOf("52", "54", "56", "60"),
            practiceCorrectIndex = 2,
            practiceExplanation = "Differences are +6, +8, +10, +12, so next difference is +14: 42 + 14 = 56 (also n(n+1) for 2×3, 3×4, ..., 7×8)."
        ),
        StudyMaterialItem(
            id = "mat_eng_1",
            subject = "English Language",
            chapterTitle = "Subject-Verb Agreement, Tenses & Prepositions",
            summary = "High-frequency SSC & Banking error-spotting grammar rules.",
            keyNotes = "• 'Each', 'Every', 'Neither of', 'Either of' take a singular verb.\n• With 'As well as / Along with / Together with', verb agrees with the FIRST subject.\n• With 'Not only...but also / Neither...nor', verb agrees with the NEARER subject.\n• 'Since' is used for point of time; 'For' is used for duration.",
            exampleProblem = "Example: 'The captain, along with his players, WAS (not were) felicitated.'\nReason: With 'along with', the verb agrees with the first subject ('The captain').",
            practiceQuestion = "Choose the grammatically correct sentence:",
            practiceOptions = listOf(
                "Neither the teacher nor the students was present.",
                "Neither the teacher nor the students were present.",
                "Each of the boys have submitted the form.",
                "He has been working here since three years."
            ),
            practiceCorrectIndex = 1,
            practiceExplanation = "With 'neither...nor', the verb agrees with the nearer subject ('students' -> plural 'were')."
        ),
        StudyMaterialItem(
            id = "mat_eng_2",
            subject = "English Language",
            chapterTitle = "One-Word Substitution, Idioms & Reading Comprehension",
            summary = "Root words, high-frequency idioms, and elimination techniques for cloze tests.",
            keyNotes = "• 'Panacea': cure for all diseases.\n• 'Ephemeral': lasting for a very short time.\n• 'Ubiquitous': present everywhere.\n• 'Bite the bullet': face a difficult situation bravely.\n• In Cloze Tests, read the full passage once for tone before filling blanks.",
            exampleProblem = "Example: 'A person who speaks many languages' -> Polyglot.",
            practiceQuestion = "What does the idiom 'Once in a blue moon' mean?",
            practiceOptions = listOf("Every night", "Very rarely", "During monsoon", "Without preparation"),
            practiceCorrectIndex = 1,
            practiceExplanation = "'Once in a blue moon' refers to something that happens very rarely."
        ),
        StudyMaterialItem(
            id = "mat_comp_1",
            subject = "Computer Knowledge",
            chapterTitle = "Computer Architecture, Memory & OS Basics",
            summary = "CPU registers, RAM vs ROM, Cache hierarchy, OSI layers, and DBMS fundamentals for Banking/SSC/RRB.",
            keyNotes = "• Fastest memory order: Registers > Cache > RAM > SSD/HDD.\n• 1 KB = 1024 Bytes; 1 MB = 1024 KB; 1 GB = 1024 MB.\n• Volatile memory: RAM, Cache. Non-volatile: ROM, EEPROM, SSD.\n• OSI Model has 7 layers (Physical, Data Link, Network, Transport, Session, Presentation, Application).",
            exampleProblem = "Question: Which memory stores the BIOS firmware used during booting?\nSolution: ROM (specifically EEPROM / Flash ROM).",
            practiceQuestion = "Which shortcut key is used to permanently delete a file in Windows without sending it to the Recycle Bin?",
            practiceOptions = listOf("Ctrl + Delete", "Shift + Delete", "Alt + Delete", "Ctrl + Shift + D"),
            practiceCorrectIndex = 1,
            practiceExplanation = "Shift + Delete bypasses the Recycle Bin and deletes the selected item permanently."
        ),
        StudyMaterialItem(
            id = "mat_comp_2",
            subject = "Computer Knowledge",
            chapterTitle = "Networking, Protocols & Cybersecurity",
            summary = "TCP/IP ports, HTTP/HTTPS, DNS, phishing, malware types, and digital India protocols.",
            keyNotes = "• HTTP uses port 80; HTTPS uses port 443; SMTP uses port 25.\n• DNS translates domain names into IP addresses.\n• Phishing: deceptive emails/sites stealing credentials. Ransomware: encrypts files for ransom.\n• Firewall filters incoming and outgoing network traffic.",
            exampleProblem = "Question: What does DNS stand for?\nSolution: Domain Name System.",
            practiceQuestion = "Which protocol is primarily used to securely transfer web pages using TLS/SSL encryption?",
            practiceOptions = listOf("FTP", "HTTP", "HTTPS", "Telnet"),
            practiceCorrectIndex = 2,
            practiceExplanation = "HTTPS (Hypertext Transfer Protocol Secure) encrypts HTTP communication using TLS/SSL."
        ),
        StudyMaterialItem(
            id = "mat_ca_1",
            subject = "Current Affairs",
            chapterTitle = "How to Master PIB, Union Schemes & Economic Surveys",
            summary = "Structured method to convert daily news into UPSC/SSC/Banking prelims and mains notes.",
            keyNotes = "• Focus on Ministry, Objective, Eligibility, and Funding Pattern for every Govt Scheme.\n• Track RBI bi-monthly MPC rates, GDP forecasts, and CPI/WPI inflation.\n• Note ISRO missions (Chandrayaan-3, Aditya-L1, Gaganyaan) with launch vehicles (LVM3, PSLV).",
            exampleProblem = "Example: Always tag news to GS Paper / Subject: e.g. 'UPI Cross-border linkage' -> Indian Economy + International Relations.",
            practiceQuestion = "Which launch vehicle successfully launched India's Aditya-L1 solar observatory mission?",
            practiceOptions = listOf("GSLV Mk-II", "PSLV-C57", "LVM3-M4", "SSLV-D2"),
            practiceCorrectIndex = 1,
            practiceExplanation = "ISRO launched Aditya-L1 on 2 September 2023 aboard PSLV-C57 from Sriharikota."
        ),
        StudyMaterialItem(
            id = "mat_ca_2",
            subject = "Current Affairs",
            chapterTitle = "Constitutional Commissions, Summits & Digital Public Infrastructure",
            summary = "Key national initiatives: 16th Finance Commission, UPI, ONDC, DigiLocker, and National Green Hydrogen Mission.",
            keyNotes = "• 16th Finance Commission (Art. 280) chaired by Dr. Arvind Panagariya (award period 2026–2031).\n• India's Digital Public Infrastructure (DPI): Aadhaar, UPI, DigiLocker, Account Aggregator.\n• National Green Hydrogen Mission aims for 5 MMT annual green hydrogen production capacity by 2030.",
            exampleProblem = "Question: Who was appointed Chairman of the 16th Finance Commission?\nSolution: Dr. Arvind Panagariya.",
            practiceQuestion = "Under which Article of the Indian Constitution is the Finance Commission constituted?",
            practiceOptions = listOf("Article 263", "Article 279A", "Article 280", "Article 312"),
            practiceCorrectIndex = 2,
            practiceExplanation = "Article 280 mandates the President to constitute a Finance Commission every five years."
        )
    )

    val mockTests: List<MockTestItem> = listOf(
        MockTestItem(
            id = "mock_upsc_gs",
            title = "UPSC CSE Prelims GS-I Mini Mock",
            examName = "UPSC Civil Services",
            category = "UPSC Civil Services",
            durationMinutes = 12,
            positiveMarks = 2.0,
            negativeMarks = 0.66,
            description = "Polity, History, Geography, Economy & Environment with authentic 1/3rd negative marking."
        ),
        MockTestItem(
            id = "mock_ssc_cgl",
            title = "SSC CGL Tier-I Practice Test",
            examName = "SSC CGL / CHSL / MTS",
            category = "SSC",
            durationMinutes = 10,
            positiveMarks = 2.0,
            negativeMarks = 0.50,
            description = "Quant, Reasoning, English & General Awareness with -0.50 negative marking."
        ),
        MockTestItem(
            id = "mock_banking_po",
            title = "IBPS & SBI PO Prelims Speed Test",
            examName = "Banking (IBPS / SBI)",
            category = "Banking",
            durationMinutes = 10,
            positiveMarks = 1.0,
            negativeMarks = 0.25,
            description = "Banking Awareness, Quantitative Aptitude, Reasoning & English with -0.25 penalty."
        ),
        MockTestItem(
            id = "mock_rrb_ntpc",
            title = "RRB NTPC & Group D CBT Mock",
            examName = "Railway (RRB NTPC / Group D)",
            category = "Railways",
            durationMinutes = 10,
            positiveMarks = 1.0,
            negativeMarks = 0.33,
            description = "General Science, Mathematics, Reasoning & Static GK with 1/3rd negative marking."
        ),
        MockTestItem(
            id = "mock_state_psc",
            title = "APPSC & TSPSC Group Screening Mock",
            examName = "State PSC (APPSC / TSPSC)",
            category = "State PSC",
            durationMinutes = 10,
            positiveMarks = 1.0,
            negativeMarks = 0.33,
            description = "Indian Polity, Economy, Geography & Current Affairs tailored for State PSC."
        ),
        MockTestItem(
            id = "mock_defence_cds",
            title = "NDA / CDS / AFCAT General Ability Mock",
            examName = "Defence (NDA / CDS / AFCAT)",
            category = "Defence",
            durationMinutes = 10,
            positiveMarks = 1.0,
            negativeMarks = 0.33,
            description = "Defence GK, Physics, History & Geography with 1/3rd negative marking."
        ),
        MockTestItem(
            id = "mock_police_si",
            title = "Police SI & Constable Practice Mock",
            examName = "Police Constable & SI",
            category = "Police",
            durationMinutes = 10,
            positiveMarks = 1.0,
            negativeMarks = 0.25,
            description = "Arithmetic, Reasoning, Constitutional Law & General Studies."
        ),
        MockTestItem(
            id = "mock_ctet",
            title = "CTET & TET General & Pedagogy Mock",
            examName = "Teaching (CTET / TET)",
            category = "Teaching",
            durationMinutes = 10,
            positiveMarks = 1.0,
            negativeMarks = 0.0,
            description = "Child Development, Inclusive Education, EVS & English (No negative marking)."
        )
    )

    val questions: List<QuestionItem> = listOf(
        // UPSC CSE Mock & PYQ
        QuestionItem(
            id = "q_upsc_1",
            testId = "mock_upsc_gs",
            subject = "Indian Polity",
            examName = "UPSC Civil Services",
            questionText = "Which of the following features of the Indian Constitution was borrowed from the Irish Constitution?",
            options = listOf(
                "Fundamental Rights",
                "Directive Principles of State Policy",
                "Concurrent List",
                "Procedure Established by Law"
            ),
            correctIndex = 1,
            explanation = "Directive Principles of State Policy (DPSP), nomination of members to Rajya Sabha, and method of election of President were borrowed from Ireland.",
            year = 2022,
            pyq = true
        ),
        QuestionItem(
            id = "q_upsc_2",
            testId = "mock_upsc_gs",
            subject = "Indian History",
            examName = "UPSC Civil Services",
            questionText = "With reference to the cultural history of India, the term 'Panchayatan' refers to:",
            options = listOf(
                "An assembly of village elders",
                "A religious sect",
                "A style of temple construction",
                "An administrative functionary"
            ),
            correctIndex = 2,
            explanation = "Panchayatan is a style of temple architecture where the main shrine is surrounded by four subsidiary shrines.",
            year = 2014,
            pyq = true
        ),
        QuestionItem(
            id = "q_upsc_3",
            testId = "mock_upsc_gs",
            subject = "Indian Geography",
            examName = "UPSC Civil Services",
            questionText = "Which one of the following rivers flows through a rift valley in India?",
            options = listOf("Godavari", "Narmada", "Krishna", "Kaveri"),
            correctIndex = 1,
            explanation = "Narmada flows westward in a rift valley between the Vindhya and Satpura ranges.",
            year = 2021,
            pyq = true
        ),
        QuestionItem(
            id = "q_upsc_4",
            testId = "mock_upsc_gs",
            subject = "Indian Economy",
            examName = "UPSC Civil Services",
            questionText = "If the Reserve Bank of India reduces the Cash Reserve Ratio (CRR), what is the immediate likely impact?",
            options = listOf(
                "Liquidity in the banking system decreases",
                "Lendable resources of commercial banks increase",
                "Interest rates sharply rise",
                "Foreign exchange reserves decline"
            ),
            correctIndex = 1,
            explanation = "Lowering CRR means banks need to park less cash with RBI, increasing their lendable liquidity.",
            year = 2023,
            pyq = true
        ),
        QuestionItem(
            id = "q_upsc_5",
            testId = "mock_upsc_gs",
            subject = "General Studies",
            examName = "UPSC Civil Services",
            questionText = "Which Schedule of the Constitution of India contains provisions regarding anti-defection?",
            options = listOf("Eighth Schedule", "Ninth Schedule", "Tenth Schedule", "Eleventh Schedule"),
            correctIndex = 2,
            explanation = "The Tenth Schedule (Anti-Defection Law) was added by the 52nd Constitutional Amendment Act, 1985.",
            year = 2020,
            pyq = true
        ),
        QuestionItem(
            id = "q_upsc_6",
            testId = "mock_upsc_gs",
            subject = "General Science",
            examName = "UPSC Civil Services",
            questionText = "Which satellite launch marked India's first dedicated solar observation mission placed at Lagrange Point L1?",
            options = listOf("Chandrayaan-3", "Aditya-L1", "AstroSat", "XPoSat"),
            correctIndex = 1,
            explanation = "Aditya-L1 was launched by ISRO in September 2023 to study the Sun from a halo orbit around L1.",
            year = 2024,
            pyq = true
        ),

        // SSC CGL Mock & PYQ
        QuestionItem(
            id = "q_ssc_1",
            testId = "mock_ssc_cgl",
            subject = "Mathematics",
            examName = "SSC CGL / CHSL / MTS",
            questionText = "If x + (1/x) = 5, what is the value of x² + (1/x²)?",
            options = listOf("21", "23", "25", "27"),
            correctIndex = 1,
            explanation = "Squaring both sides: x² + 1/x² + 2 = 25, hence x² + 1/x² = 23.",
            year = 2023,
            pyq = true
        ),
        QuestionItem(
            id = "q_ssc_2",
            testId = "mock_ssc_cgl",
            subject = "Reasoning Ability",
            examName = "SSC CGL / CHSL / MTS",
            questionText = "In a certain code, 'DELHI' is written as '73541' and 'CALCUTTA' as '82589662'. How is 'CALICUT' written?",
            options = listOf("8251896", "8251986", "8521896", "8251869"),
            correctIndex = 0,
            explanation = "Direct letter-to-digit substitution: C=8, A=2, L=5, I=1, C=8, U=9, T=6 -> 8251896.",
            year = 2022,
            pyq = true
        ),
        QuestionItem(
            id = "q_ssc_3",
            testId = "mock_ssc_cgl",
            subject = "English Language",
            examName = "SSC CGL / CHSL / MTS",
            questionText = "Select the most appropriate synonym of the word 'PRUDENT':",
            options = listOf("Reckless", "Wise", "Hasty", "Stubborn"),
            correctIndex = 1,
            explanation = "'Prudent' means acting with or showing care and thought for the future (wise/judicious).",
            year = 2023,
            pyq = true
        ),
        QuestionItem(
            id = "q_ssc_4",
            testId = "mock_ssc_cgl",
            subject = "Indian History",
            examName = "SSC CGL / CHSL / MTS",
            questionText = "Who founded the 'Servants of India Society' in 1905?",
            options = listOf("Bal Gangadhar Tilak", "Gopal Krishna Gokhale", "Lala Lajpat Rai", "Dadabhai Naoroji"),
            correctIndex = 1,
            explanation = "Gopal Krishna Gokhale founded the Servants of India Society in Pune in 1905.",
            year = 2022,
            pyq = true
        ),
        QuestionItem(
            id = "q_ssc_5",
            testId = "mock_ssc_cgl",
            subject = "General Knowledge",
            examName = "SSC CGL / CHSL / MTS",
            questionText = "Which Indian classical dance form is associated with Rukmini Devi Arundale?",
            options = listOf("Kathak", "Bharatanatyam", "Odissi", "Manipuri"),
            correctIndex = 1,
            explanation = "Rukmini Devi Arundale played a pivotal role in the revival of Bharatanatyam and founded Kalakshetra.",
            year = 2023,
            pyq = true
        ),
        QuestionItem(
            id = "q_ssc_6",
            testId = "mock_ssc_cgl",
            subject = "Mathematics",
            examName = "SSC CGL / CHSL / MTS",
            questionText = "A shopkeeper sells an article at ₹720 after allowing a 10% discount on the marked price. What is the marked price?",
            options = listOf("₹780", "₹800", "₹820", "₹850"),
            correctIndex = 1,
            explanation = "90% of MP = 720, so MP = (720 / 90) × 100 = ₹800.",
            year = 2024,
            pyq = true
        ),

        // Banking Mock & PYQ
        QuestionItem(
            id = "q_bank_1",
            testId = "mock_banking_po",
            subject = "Indian Economy",
            examName = "Banking (IBPS / SBI)",
            questionText = "In banking terminology, what does 'IFSC' stand for?",
            options = listOf(
                "Indian Financial System Code",
                "International Fund Settlement Code",
                "Indian Fiscal Security Code",
                "Interbank Financial Service Code"
            ),
            correctIndex = 0,
            explanation = "IFSC is an 11-character alphanumeric code (Indian Financial System Code) identifying bank branches for NEFT/RTGS.",
            year = 2023,
            pyq = true
        ),
        QuestionItem(
            id = "q_bank_2",
            testId = "mock_banking_po",
            subject = "Computer Knowledge",
            examName = "Banking (IBPS / SBI)",
            questionText = "Which type of memory is both non-volatile and electrically erasable?",
            options = listOf("SRAM", "DRAM", "EEPROM", "Cache"),
            correctIndex = 2,
            explanation = "EEPROM (Electrically Erasable Programmable Read-Only Memory) retains data without power and can be erased electrically.",
            year = 2022,
            pyq = true
        ),
        QuestionItem(
            id = "q_bank_3",
            testId = "mock_banking_po",
            subject = "Mathematics",
            examName = "Banking (IBPS / SBI)",
            questionText = "Find the compound interest on ₹10,000 for 2 years at 10% per annum compounded annually.",
            options = listOf("₹2,000", "₹2,100", "₹2,200", "₹2,500"),
            correctIndex = 1,
            explanation = "Amount = 10000 × (1.1)² = 12,100. Compound Interest = 12,100 - 10,000 = ₹2,100.",
            year = 2023,
            pyq = true
        ),
        QuestionItem(
            id = "q_bank_4",
            testId = "mock_banking_po",
            subject = "Reasoning Ability",
            examName = "Banking (IBPS / SBI)",
            questionText = "Six friends A, B, C, D, E, F sit in a row facing North. C is between A and E. B is to the immediate right of E. F is at the right end. Who is at the left end?",
            options = listOf("A", "D", "B", "E"),
            correctIndex = 1,
            explanation = "Order from left: D - A - C - E - B - F (if D is left of A) or let's verify: A-C-E-B-F leaves D at the left end.",
            year = 2023,
            pyq = false
        ),
        QuestionItem(
            id = "q_bank_5",
            testId = "mock_banking_po",
            subject = "English Language",
            examName = "Banking (IBPS / SBI)",
            questionText = "Choose the word that best fills the blank: 'The central bank adopted a ________ stance to keep inflation under control.'",
            options = listOf("negligent", "calibrated", "frivolous", "ambiguous"),
            correctIndex = 1,
            explanation = "'Calibrated' means carefully assessed and adjusted, fitting monetary policy context.",
            year = 2024,
            pyq = false
        ),
        QuestionItem(
            id = "q_bank_6",
            testId = "mock_banking_po",
            subject = "Current Affairs",
            examName = "Banking (IBPS / SBI)",
            questionText = "Which institution operates the Unified Payments Interface (UPI) in India?",
            options = listOf("SEBI", "NABARD", "NPCI", "SIDBI"),
            correctIndex = 2,
            explanation = "National Payments Corporation of India (NPCI) developed and operates UPI.",
            year = 2023,
            pyq = true
        ),

        // RRB NTPC Mock & PYQ
        QuestionItem(
            id = "q_rrb_1",
            testId = "mock_rrb_ntpc",
            subject = "General Science",
            examName = "Railway (RRB NTPC / Group D)",
            questionText = "Which gas is primarily responsible for the greenhouse effect on Earth?",
            options = listOf("Nitrogen", "Oxygen", "Carbon Dioxide", "Argon"),
            correctIndex = 2,
            explanation = "Carbon dioxide (along with water vapour and methane) traps outgoing infrared radiation.",
            year = 2021,
            pyq = true
        ),
        QuestionItem(
            id = "q_rrb_2",
            testId = "mock_rrb_ntpc",
            subject = "Mathematics",
            examName = "Railway (RRB NTPC / Group D)",
            questionText = "A and B can complete a task in 10 days and 15 days respectively. Working together, how many days will they take?",
            options = listOf("5 days", "6 days", "7.5 days", "8 days"),
            correctIndex = 1,
            explanation = "1/10 + 1/15 = 5/30 = 1/6, so they finish together in 6 days.",
            year = 2021,
            pyq = true
        ),
        QuestionItem(
            id = "q_rrb_3",
            testId = "mock_rrb_ntpc",
            subject = "General Knowledge",
            examName = "Railway (RRB NTPC / Group D)",
            questionText = "Where is the headquarters of South Central Railway (SCR) located?",
            options = listOf("Vijayawada", "Secunderabad", "Visakhapatnam", "Guntur"),
            correctIndex = 1,
            explanation = "South Central Railway is headquartered at Secunderabad, Telangana.",
            year = 2022,
            pyq = true
        ),
        QuestionItem(
            id = "q_rrb_4",
            testId = "mock_rrb_ntpc",
            subject = "Computer Knowledge",
            examName = "Railway (RRB NTPC / Group D)",
            questionText = "What does 'HTTP' stand for in web addresses?",
            options = listOf(
                "HyperText Transfer Protocol",
                "High Transmission Text Process",
                "Hyperlink Tracking Transport Protocol",
                "Hybrid Text Transfer Program"
            ),
            correctIndex = 0,
            explanation = "HTTP stands for HyperText Transfer Protocol, the foundation of web data communication.",
            year = 2021,
            pyq = true
        ),
        QuestionItem(
            id = "q_rrb_5",
            testId = "mock_rrb_ntpc",
            subject = "Reasoning Ability",
            examName = "Railway (RRB NTPC / Group D)",
            questionText = "Find the odd one out: Copper, Aluminium, Iron, Brass",
            options = listOf("Copper", "Aluminium", "Iron", "Brass"),
            correctIndex = 3,
            explanation = "Copper, Aluminium, and Iron are pure metallic elements, whereas Brass is an alloy (Copper + Zinc).",
            year = 2022,
            pyq = true
        ),

        // State PSC (APPSC / TSPSC)
        QuestionItem(
            id = "q_psc_1",
            testId = "mock_state_psc",
            subject = "Indian Polity",
            examName = "State PSC (APPSC / TSPSC)",
            questionText = "Which Constitutional Amendment lowered the voting age in India from 21 years to 18 years?",
            options = listOf("42nd Amendment", "52nd Amendment", "61st Amendment", "73rd Amendment"),
            correctIndex = 2,
            explanation = "The 61st Constitutional Amendment Act, 1988 reduced the voting age from 21 to 18 years under Article 326.",
            year = 2023,
            pyq = true
        ),
        QuestionItem(
            id = "q_psc_2",
            testId = "mock_state_psc",
            subject = "Indian Geography",
            examName = "State PSC (APPSC / TSPSC)",
            questionText = "Which of the following is the largest brackish water lagoon in India?",
            options = listOf("Pulicat Lake", "Chilika Lake", "Kolleru Lake", "Vembanad Lake"),
            correctIndex = 1,
            explanation = "Chilika Lake in Odisha is Asia's largest brackish water lagoon.",
            year = 2022,
            pyq = true
        ),
        QuestionItem(
            id = "q_psc_3",
            testId = "mock_state_psc",
            subject = "Indian Economy",
            examName = "State PSC (APPSC / TSPSC)",
            questionText = "The headquarters of the National Bank for Agriculture and Rural Development (NABARD) is in:",
            options = listOf("New Delhi", "Hyderabad", "Mumbai", "Bengaluru"),
            correctIndex = 2,
            explanation = "NABARD was established in 1982 on the recommendation of the Sivaraman Committee and is headquartered in Mumbai.",
            year = 2023,
            pyq = true
        ),
        QuestionItem(
            id = "q_psc_4",
            testId = "mock_state_psc",
            subject = "Indian History",
            examName = "State PSC (APPSC / TSPSC)",
            questionText = "Who composed the famous Telugu literary work 'Amuktamalyada'?",
            options = listOf("Allasani Peddana", "Sri Krishnadevaraya", "Tenali Ramakrishna", "Nannaya"),
            correctIndex = 1,
            explanation = "Vijayanagara Emperor Sri Krishnadevaraya authored the epic Telugu poem Amuktamalyada.",
            year = 2023,
            pyq = true
        ),
        QuestionItem(
            id = "q_psc_5",
            testId = "mock_state_psc",
            subject = "General Studies",
            examName = "State PSC (APPSC / TSPSC)",
            questionText = "Under which Article can a State Governor reserve a bill for the consideration of the President?",
            options = listOf("Article 161", "Article 200", "Article 213", "Article 356"),
            correctIndex = 1,
            explanation = "Article 200 empowers the Governor to assent, withhold assent, or reserve a bill for the President's consideration.",
            year = 2024,
            pyq = true
        ),

        // Defence Mock & PYQ
        QuestionItem(
            id = "q_def_1",
            testId = "mock_defence_cds",
            subject = "General Knowledge",
            examName = "Defence (NDA / CDS / AFCAT)",
            questionText = "Where is the Indian Military Academy (IMA) located?",
            options = listOf("Khadakwasla", "Dehradun", "Wellington", "Mhow"),
            correctIndex = 1,
            explanation = "Indian Military Academy (IMA) is located in Dehradun, Uttarakhand; NDA is at Khadakwasla, Pune.",
            year = 2023,
            pyq = true
        ),
        QuestionItem(
            id = "q_def_2",
            testId = "mock_defence_cds",
            subject = "General Science",
            examName = "Defence (NDA / CDS / AFCAT)",
            questionText = "Which instrument is used to measure atmospheric pressure?",
            options = listOf("Hygrometer", "Barometer", "Anemometer", "Altimeter"),
            correctIndex = 1,
            explanation = "A barometer measures atmospheric pressure; hygrometer measures humidity; anemometer measures wind speed.",
            year = 2022,
            pyq = true
        ),
        QuestionItem(
            id = "q_def_3",
            testId = "mock_defence_cds",
            subject = "Indian Geography",
            examName = "Defence (NDA / CDS / AFCAT)",
            questionText = "Which channel separates Andaman Islands from Nicobar Islands?",
            options = listOf("Eight Degree Channel", "Nine Degree Channel", "Ten Degree Channel", "Duncan Passage"),
            correctIndex = 2,
            explanation = "The Ten Degree Channel separates Little Andaman from Car Nicobar.",
            year = 2023,
            pyq = true
        ),
        QuestionItem(
            id = "q_def_4",
            testId = "mock_defence_cds",
            subject = "Indian History",
            examName = "Defence (NDA / CDS / AFCAT)",
            questionText = "Operation Vijay (1999) is associated with which conflict?",
            options = listOf("Goa Liberation", "Kargil Conflict", "1971 Indo-Pak War", "Siachen Operation"),
            correctIndex = 1,
            explanation = "Operation Vijay was the Indian Armed Forces operation to clear Kargil heights in 1999.",
            year = 2022,
            pyq = true
        ),
        QuestionItem(
            id = "q_def_5",
            testId = "mock_defence_cds",
            subject = "General Science",
            examName = "Defence (NDA / CDS / AFCAT)",
            questionText = "What is the escape velocity from the surface of the Earth (approximately)?",
            options = listOf("7.9 km/s", "9.8 km/s", "11.2 km/s", "14.5 km/s"),
            correctIndex = 2,
            explanation = "Earth's escape velocity is approximately 11.2 km/s.",
            year = 2021,
            pyq = true
        ),

        // Police Mock
        QuestionItem(
            id = "q_pol_1",
            testId = "mock_police_si",
            subject = "Indian Polity",
            examName = "Police Constable & SI",
            questionText = "Under which Article of the Indian Constitution is 'Equality before Law' guaranteed?",
            options = listOf("Article 14", "Article 17", "Article 19", "Article 21"),
            correctIndex = 0,
            explanation = "Article 14 guarantees equality before law and equal protection of laws within the territory of India.",
            year = 2023,
            pyq = true
        ),
        QuestionItem(
            id = "q_pol_2",
            testId = "mock_police_si",
            subject = "Mathematics",
            examName = "Police Constable & SI",
            questionText = "The ratio of two numbers is 3:5 and their sum is 96. Find the larger number.",
            options = listOf("36", "48", "60", "72"),
            correctIndex = 2,
            explanation = "8 parts = 96 -> 1 part = 12. Larger number = 5 × 12 = 60.",
            year = 2022,
            pyq = true
        ),
        QuestionItem(
            id = "q_pol_3",
            testId = "mock_police_si",
            subject = "Reasoning Ability",
            examName = "Police Constable & SI",
            questionText = "If South-East becomes North, North-East becomes West, what will West become?",
            options = listOf("South-East", "North-West", "South-West", "North-East"),
            correctIndex = 0,
            explanation = "Each direction rotates 135° clockwise. Rotating West 135° clockwise gives South-East.",
            year = 2022,
            pyq = true
        ),
        QuestionItem(
            id = "q_pol_4",
            testId = "mock_police_si",
            subject = "General Science",
            examName = "Police Constable & SI",
            questionText = "Which blood cells help in clotting of blood?",
            options = listOf("RBCs", "WBCs", "Platelets", "Plasma"),
            correctIndex = 2,
            explanation = "Platelets (Thrombocytes) release clotting factors that help stop bleeding.",
            year = 2023,
            pyq = true
        ),
        QuestionItem(
            id = "q_pol_5",
            testId = "mock_police_si",
            subject = "General Knowledge",
            examName = "Police Constable & SI",
            questionText = "National Police Academy (SVPNPA) is located in which city?",
            options = listOf("Pune", "Hyderabad", "Dehradun", "Lucknow"),
            correctIndex = 1,
            explanation = "Sardar Vallabhbhai Patel National Police Academy (SVPNPA) is located in Hyderabad.",
            year = 2023,
            pyq = true
        ),

        // CTET / Teaching Mock
        QuestionItem(
            id = "q_ctet_1",
            testId = "mock_ctet",
            subject = "General Studies",
            examName = "Teaching (CTET / TET)",
            questionText = "According to Lev Vygotsky, the 'Zone of Proximal Development' (ZPD) represents:",
            options = listOf(
                "Tasks a learner can only fail at",
                "The gap between independent performance and assisted performance",
                "Innate biological reflexes",
                "Rote memorization stages"
            ),
            correctIndex = 1,
            explanation = "Vygotsky defined ZPD as the distance between actual independent development and potential development under guidance.",
            year = 2023,
            pyq = true
        ),
        QuestionItem(
            id = "q_ctet_2",
            testId = "mock_ctet",
            subject = "Indian Polity",
            examName = "Teaching (CTET / TET)",
            questionText = "Which Constitutional Amendment made Free and Compulsory Education (Article 21A) a Fundamental Right?",
            options = listOf("42nd Amendment", "73rd Amendment", "86th Amendment", "91st Amendment"),
            correctIndex = 2,
            explanation = "The 86th Constitutional Amendment Act, 2002 inserted Article 21A (Right to Education for ages 6–14).",
            year = 2022,
            pyq = true
        ),
        QuestionItem(
            id = "q_ctet_3",
            testId = "mock_ctet",
            subject = "English Language",
            examName = "Teaching (CTET / TET)",
            questionText = "In language pedagogy, 'Skimming' a passage means reading to:",
            options = listOf(
                "Find a specific date or number",
                "Get the general gist or overview",
                "Memorize every grammar rule",
                "Translate word by word"
            ),
            correctIndex = 1,
            explanation = "Skimming aims to grasp the main idea/gist quickly, whereas scanning looks for specific facts.",
            year = 2023,
            pyq = true
        ),
        QuestionItem(
            id = "q_ctet_4",
            testId = "mock_ctet",
            subject = "General Studies",
            examName = "Teaching (CTET / TET)",
            questionText = "National Education Policy (NEP) 2020 proposes which curricular and pedagogical structure?",
            options = listOf("10 + 2", "5 + 3 + 3 + 4", "6 + 2 + 2 + 2", "4 + 4 + 4"),
            correctIndex = 1,
            explanation = "NEP 2020 replaces 10+2 with the 5+3+3+4 design covering ages 3 to 18.",
            year = 2023,
            pyq = true
        ),
        QuestionItem(
            id = "q_ctet_5",
            testId = "mock_ctet",
            subject = "General Science",
            examName = "Teaching (CTET / TET)",
            questionText = "Which of the following is an insectivorous plant taught in NCERT EVS?",
            options = listOf("Cuscuta", "Nepenthes (Pitcher plant)", "Aloe Vera", "Bryophyllum"),
            correctIndex = 1,
            explanation = "Nepenthes (Pitcher plant), found in Meghalaya in India, traps insects to fulfill nitrogen needs.",
            year = 2022,
            pyq = true
        )
    )

    val currentAffairs: List<CurrentAffairsItem> = listOf(
        CurrentAffairsItem(
            id = "ca_national_1",
            title = "16th Finance Commission Constitutional Mandate & Terms of Reference",
            category = "National News",
            summary = "Constituted under Article 280 under Chairperson Dr. Arvind Panagariya to recommend vertical and horizontal tax devolution for 2026–2031.",
            keyPoints = "• Article 280 empowers the President to constitute a Finance Commission.\n• Recommends Centre-State net tax proceeds distribution.\n• Reviews financing arrangements for Disaster Management under Disaster Management Act, 2005.",
            publishedDate = "Verified Reference",
            sourceName = "Press Information Bureau (PIB)",
            sourceUrl = "https://pib.gov.in",
            quizQuestion = "Who is the Chairperson of the 16th Finance Commission of India?",
            quizOptions = listOf("N.K. Singh", "Dr. Arvind Panagariya", "Urjit Patel", "Bibek Debroy"),
            quizCorrectIndex = 1,
            quizExplanation = "Dr. Arvind Panagariya, former Vice Chairman of NITI Aayog, was appointed Chairperson of the 16th Finance Commission."
        ),
        CurrentAffairsItem(
            id = "ca_schemes_1",
            title = "PM Surya Ghar: Muft Bijli Yojana Clean Energy Push",
            category = "Government Schemes",
            summary = "Central scheme supporting rooftop solar installation for residential households with direct subsidy and up to 300 units of free electricity per month.",
            keyPoints = "• Target: 1 crore residential households.\n• Direct financial subsidy credited to beneficiary bank accounts.\n• Implemented via Ministry of New and Renewable Energy (MNRE).",
            publishedDate = "Verified Reference",
            sourceName = "Ministry of New & Renewable Energy (PIB)",
            sourceUrl = "https://pmsuryaghar.gov.in",
            quizQuestion = "Which Ministry implements the PM Surya Ghar: Muft Bijli Yojana?",
            quizOptions = listOf("Ministry of Power", "Ministry of New and Renewable Energy", "Ministry of Housing", "Ministry of Finance"),
            quizCorrectIndex = 1,
            quizExplanation = "MNRE is the nodal ministry implementing PM Surya Ghar: Muft Bijli Yojana."
        ),
        CurrentAffairsItem(
            id = "ca_economy_1",
            title = "UPI Global Expansion & RBI Digital Payments Vision",
            category = "Economy & Banking",
            summary = "NPCI International (NIPL) expands UPI QR and fast-payment linkages across partner nations to reduce remittance costs.",
            keyPoints = "• Developed by NPCI under RBI oversight.\n• Enables instant cross-border merchant payments and remittances.\n• Supports financial inclusion and low-cost digital transactions.",
            publishedDate = "Verified Reference",
            sourceName = "Reserve Bank of India (RBI)",
            sourceUrl = "https://www.rbi.org.in",
            quizQuestion = "Which subsidiary of NPCI handles international expansion of UPI and RuPay?",
            quizOptions = listOf("NPCI Bharat BillPay", "NPCI International Payments Ltd (NIPL)", "IDRBT", "DICGC"),
            quizCorrectIndex = 1,
            quizExplanation = "NPCI International Payments Limited (NIPL) drives global deployment of UPI and RuPay."
        ),
        CurrentAffairsItem(
            id = "ca_scitech_1",
            title = "ISRO Aditya-L1 & Chandrayaan-3 Scientific Milestones",
            category = "Science & Technology",
            summary = "India's space programme achieved soft landing near the Lunar South Pole (Shiv Shakti Point) and continuous solar observation at L1.",
            keyPoints = "• National Space Day observed on August 23 commemorating Chandrayaan-3 landing.\n• Aditya-L1 orbits Sun-Earth Lagrange Point L1 (~1.5 million km from Earth).\n• XPoSat studies X-ray polarization from cosmic sources.",
            publishedDate = "Verified Reference",
            sourceName = "ISRO Official Portal",
            sourceUrl = "https://www.isro.gov.in",
            quizQuestion = "On which date is India's National Space Day celebrated?",
            quizOptions = listOf("July 14", "August 15", "August 23", "September 2"),
            quizCorrectIndex = 2,
            quizExplanation = "August 23 is celebrated as National Space Day to mark Chandrayaan-3's historic lunar landing."
        ),
        CurrentAffairsItem(
            id = "ca_intl_1",
            title = "India's Global Biofuels Alliance & International Solar Alliance",
            category = "International News",
            summary = "India leads clean-energy multilateral coalitions promoting sustainable biofuels and solar adoption across the Global South.",
            keyPoints = "• Global Biofuels Alliance (GBA) launched during India's G20 Presidency.\n• International Solar Alliance headquartered in Gurugram, India.\n• Focuses on ethanol blending and green energy financing.",
            publishedDate = "Verified Reference",
            sourceName = "Ministry of External Affairs / PIB",
            sourceUrl = "https://pib.gov.in",
            quizQuestion = "During which multilateral summit was the Global Biofuels Alliance launched?",
            quizOptions = listOf("COP26 Glasgow", "G20 New Delhi Summit", "BRICS Kazan", "SCO Samarkand"),
            quizCorrectIndex = 1,
            quizExplanation = "India, Brazil, and the US spearheaded the launch of the Global Biofuels Alliance at the 2023 G20 New Delhi Summit."
        ),
        CurrentAffairsItem(
            id = "ca_appt_1",
            title = "Constitutional & Statutory Appointments Framework",
            category = "Appointments",
            summary = "Key appointment procedures for Election Commission, CAG, Chief Justice of India, and UPSC Chairperson.",
            keyPoints = "• Election Commission (Art. 324): Chief Election Commissioner and Election Commissioners.\n• Chief Justice of India appointed by President under Art. 124.\n• UPSC Chairperson & Members appointed by President under Art. 316.",
            publishedDate = "Verified Reference",
            sourceName = "Election Commission & India Code",
            sourceUrl = "https://www.eci.gov.in",
            quizQuestion = "What is the tenure of the Comptroller and Auditor General (CAG) of India?",
            quizOptions = listOf("5 years or 62 years", "6 years or 65 years", "4 years or 60 years", "5 years or 65 years"),
            quizCorrectIndex = 1,
            quizExplanation = "The CAG holds office for a term of 6 years or up to the age of 65 years, whichever is earlier."
        ),
        CurrentAffairsItem(
            id = "ca_awards_1",
            title = "National Honours: Bharat Ratna, Padma & Major Dhyan Chand Khel Ratna",
            category = "Awards & Sports",
            summary = "Overview of India's highest civilian and sporting honours frequently asked in SSC, Banking, and Railway exams.",
            keyPoints = "• Bharat Ratna & Padma Awards announced annually around Republic Day.\n• Major Dhyan Chand Khel Ratna is India's highest sporting honour.\n• Arjuna Award recognizes consistent outstanding performance over 4 years.",
            publishedDate = "Verified Reference",
            sourceName = "Ministry of Home Affairs / Padma Portal",
            sourceUrl = "https://www.padmaawards.gov.in",
            quizQuestion = "Which is India's highest sporting honour?",
            quizOptions = listOf("Arjuna Award", "Dronacharya Award", "Major Dhyan Chand Khel Ratna", "Rashtriya Khel Protsahan Puraskar"),
            quizCorrectIndex = 2,
            quizExplanation = "Major Dhyan Chand Khel Ratna Award (formerly Rajiv Gandhi Khel Ratna) is India's highest sporting honour."
        )
    )

    // Authentic official examination portals — no fabricated dates or fake vacancy figures
    val notifications: List<NotificationItem> = listOf(
        NotificationItem(
            id = "notif_upsc_cal",
            title = "UPSC Annual Examination Calendar & Official Notices",
            organization = "Union Public Service Commission (UPSC)",
            examName = "UPSC Civil Services / NDA / CDS",
            category = "Exam Schedule",
            statusText = "Official Portal • Verify Live Dates",
            applicationStart = "See Official Calendar",
            applicationEnd = "See Official Calendar",
            examDateText = "Published on upsc.gov.in",
            officialUrl = "https://upsc.gov.in/examinations/exam-calendar"
        ),
        NotificationItem(
            id = "notif_ssc_portal",
            title = "SSC Examination Calendar, CGL / CHSL / MTS Notices",
            organization = "Staff Selection Commission (SSC)",
            examName = "SSC CGL / CHSL / MTS",
            category = "Recruitment",
            statusText = "Official Portal • Verify Live Notices",
            applicationStart = "See Official Notice",
            applicationEnd = "See Official Notice",
            examDateText = "Published on ssc.gov.in",
            officialUrl = "https://ssc.gov.in"
        ),
        NotificationItem(
            id = "notif_ibps_portal",
            title = "IBPS CRP PO / Clerk / RRB Official Notifications & Admit Cards",
            organization = "Institute of Banking Personnel Selection",
            examName = "Banking (IBPS / SBI)",
            category = "Admit Card",
            statusText = "Official Portal • Verify Call Letters",
            applicationStart = "See Official CRP",
            applicationEnd = "See Official CRP",
            examDateText = "Published on ibps.in",
            officialUrl = "https://www.ibps.in"
        ),
        NotificationItem(
            id = "notif_sbi_careers",
            title = "State Bank of India Recruitment Results & Careers",
            organization = "State Bank of India (SBI)",
            examName = "Banking (IBPS / SBI)",
            category = "Result & Answer Key",
            statusText = "Official Portal • Verify Results",
            applicationStart = "See SBI Careers",
            applicationEnd = "See SBI Careers",
            examDateText = "Published on sbi.co.in",
            officialUrl = "https://sbi.co.in/web/careers"
        ),
        NotificationItem(
            id = "notif_rrb_portal",
            title = "Railway Recruitment Board (RRB) CEN & CBT Updates",
            organization = "Railway Recruitment Boards",
            examName = "Railway (RRB NTPC / Group D)",
            category = "Recruitment",
            statusText = "Official Portal • Verify CEN Status",
            applicationStart = "See Official CEN",
            applicationEnd = "See Official CEN",
            examDateText = "Published on rrbcdg.gov.in",
            officialUrl = "https://www.rrbcdg.gov.in"
        ),
        NotificationItem(
            id = "notif_appsc_portal",
            title = "APPSC Group I/II/IV Official Notifications & Keys",
            organization = "Andhra Pradesh Public Service Commission",
            examName = "State PSC (APPSC / TSPSC)",
            category = "Result & Answer Key",
            statusText = "Official Portal • Verify Keys",
            applicationStart = "See Official Portal",
            applicationEnd = "See Official Portal",
            examDateText = "Published on psc.ap.gov.in",
            officialUrl = "https://psc.ap.gov.in"
        ),
        NotificationItem(
            id = "notif_tspsc_portal",
            title = "TSPSC Group Services Hall Tickets & Schedules",
            organization = "Telangana Public Service Commission",
            examName = "State PSC (APPSC / TSPSC)",
            category = "Admit Card",
            statusText = "Official Portal • Verify Hall Tickets",
            applicationStart = "See Official Portal",
            applicationEnd = "See Official Portal",
            examDateText = "Published on tspsc.gov.in",
            officialUrl = "https://www.tspsc.gov.in"
        ),
        NotificationItem(
            id = "notif_ctet_portal",
            title = "CTET Information Bulletin, Admit Card & Answer Keys",
            organization = "Central Board of Secondary Education (CBSE)",
            examName = "Teaching (CTET / TET)",
            category = "Exam Schedule",
            statusText = "Official Portal • Verify Bulletin",
            applicationStart = "See CTET Portal",
            applicationEnd = "See CTET Portal",
            examDateText = "Published on ctet.nic.in",
            officialUrl = "https://ctet.nic.in"
        )
    )
}
