package com.example.data.local.seed

import com.example.data.local.entity.SubjectEntity
import com.example.data.local.entity.TestPaperEntity

data class SeedQuestionItem(
  val questionText: String,
  val optionA: String,
  val optionB: String,
  val optionC: String,
  val optionD: String,
  val correctOptionIndex: Int,
  val explanation: String,
)

data class SeedSubjectBundle(
  val subject: SubjectEntity,
  val testTitleMr: String,
  val testTitleHi: String,
  val testTitleEn: String,
  val initialStatus: String,
  val questions: List<SeedQuestionItem>,
)

object SeedSubjectsData {
  fun buildBundles(): List<SeedSubjectBundle> = listOf(
    SeedSubjectBundle(
      subject = SubjectEntity(
        nameMr = "मराठी व्याकरण",
        nameHi = "मराठी व्याकरण",
        nameEn = "Marathi Grammar",
        descriptionMr = "वर्णविचार, शब्दांच्या जाती, संधी, समास, प्रयोग आणि अलंकार",
        descriptionHi = "वर्णविचार, शब्द भेद, संधि, समास, प्रयोग और अलंकार",
        descriptionEn = "Phonetics, Parts of Speech, Sandhi, Samas, Prayog & Figures of Speech",
        studyNotesMr = "• शब्दांच्या ८ जाती: नाम, सर्वनाम, विशेषण, क्रियापद (विकारी) आणि क्रियाविशेषण, शब्दयोगी, उभयान्वयी, केवलप्रयोगी (अविकारी).\n• संधीचे ३ प्रकार: स्वरसंधी, व्यंजनसंधी, विसर्गसंधी.\n• समासाचे मुख्य ४ प्रकार: अव्ययीभाव, तत्पुरुष, द्वंद्व, बहुव्रीही.\n• प्रयोगाचे ३ प्रकार: कर्तरी, कर्मणी, भावे प्रयोग.",
        studyNotesHi = "• शब्द के 8 भेद: 4 विकारी (संज्ञा, सर्वनाम, विशेषण, क्रिया) और 4 अविकारी (अव्यय).\n• संधि के 3 मुख्य प्रकार: स्वर, व्यंजन और विसर्ग संधि.\n• समास के 4 प्रमुख प्रकार: अव्ययीभाव, तत्पुरुष, द्वंद्व, बहुव्रीहि.\n• मराठी प्रयोग: कर्तरी, कर्मणी और भावे प्रयोग.",
        studyNotesEn = "• 8 Parts of Speech in Marathi: 4 Inflected (Naam, Sarvanaam, Visheshan, Kriyapad) and 4 Uninflected (Avyay).\n• 3 Sandhi Types: Swar, Vyanjan, and Visarga Sandhi.\n• 4 Main Samas: Avyayibhav, Tatpurush, Dwandwa, and Bahuvrihi.\n• 3 Prayog: Kartari, Karmani, and Bhave.",
        iconKey = "language",
      ),
      testTitleMr = "मराठी व्याकरण — २० गुण सराव चाचणी १",
      testTitleHi = "मराठी व्याकरण — 20 अंक अभ्यास टेस्ट 1",
      testTitleEn = "Marathi Grammar — 20 Marks Test 1",
      initialStatus = TestPaperEntity.STATUS_APPROVED_LIVE,
      questions = SeedQuestionsMarathiAndGk.marathiGrammarQuestions,
    ),
    SeedSubjectBundle(
      subject = SubjectEntity(
        nameMr = "सामान्य ज्ञान (GK)",
        nameHi = "सामान्य ज्ञान (GK)",
        nameEn = "General Knowledge",
        descriptionMr = "महाराष्ट्राचा इतिहास, भूगोल, भारतीय राज्यघटना आणि सामान्य विज्ञान",
        descriptionHi = "महाराष्ट्र का इतिहास, भूगोल, भारतीय संविधान और सामान्य विज्ञान",
        descriptionEn = "Maharashtra History, Geography, Indian Constitution & General Science",
        studyNotesMr = "• महाराष्ट्र राज्याची स्थापना: १ मे १९६०.\n• महाराष्ट्रात एकूण ३६ जिल्हे व ६ प्रशासकीय विभाग आहेत.\n• भारतीय राज्यघटनेचा स्वीकार: २६ नोव्हेंबर १९४९; अंमलबजावणी: २६ जानेवारी १९५०.\n• गोदावरी ही महाराष्ट्रातील सर्वात लांब नदी असून तिला 'दक्षिण गंगा' म्हणतात.",
        studyNotesHi = "• महाराष्ट्र राज्य की स्थापना: 1 मई 1960.\n• महाराष्ट्र में कुल 36 जिले और 6 प्रशासनिक संभाग हैं.\n• भारतीय संविधान अपनाया गया: 26 नवंबर 1949; लागू हुआ: 26 जनवरी 1950.\n• गोदावरी महाराष्ट्र की सबसे लंबी नदी है, जिसे 'दक्षिण गंगा' कहा जाता है.",
        studyNotesEn = "• Maharashtra Formation Day: 1 May 1960 (36 districts, 6 divisions).\n• Indian Constitution adopted on 26 Nov 1949 and enforced on 26 Jan 1950.\n• Godavari is the longest river in Maharashtra, often called 'Dakshin Ganga'.",
        iconKey = "public",
      ),
      testTitleMr = "सामान्य ज्ञान — २० गुण सराव चाचणी १",
      testTitleHi = "सामान्य ज्ञान — 20 अंक अभ्यास टेस्ट 1",
      testTitleEn = "General Knowledge — 20 Marks Test 1",
      initialStatus = TestPaperEntity.STATUS_APPROVED_LIVE,
      questions = SeedQuestionsMarathiAndGk.gkQuestions,
    ),
    SeedSubjectBundle(
      subject = SubjectEntity(
        nameMr = "गणित व बुद्धिमत्ता",
        nameHi = "गणित और तर्कशक्ति",
        nameEn = "Mathematics & Reasoning",
        descriptionMr = "शेकडेवारी, सरासरी, काळ-काम-वेग, सरळव्याज आणि संख्यामालिका",
        descriptionHi = "प्रतिशत, औसत, समय-कार्य-दूरी, साधारण ब्याज और संख्या श्रृंखला",
        descriptionEn = "Percentages, Averages, Time-Work-Speed, Simple Interest & Number Series",
        studyNotesMr = "• सरासरी = (सर्व संख्यांची बेरीज) ÷ (एकूण संख्या).\n• नफा % = (नफा ÷ खरेदी किंमत) × १००.\n• सरळव्याज = (मुद्दल × दर × काळ) ÷ १००.\n• वेग = अंतर ÷ वेळ (किमी/तास चे मी/से करण्यासाठी ५/१८ ने गुणा).",
        studyNotesHi = "• औसत = (सभी संख्याओं का योग) ÷ (कुल संख्याएं).\n• लाभ % = (लाभ ÷ क्रय मूल्य) × 100.\n• साधारण ब्याज = (मूलधन × दर × समय) ÷ 100.\n• गति = दूरी ÷ समय (km/h को m/s में बदलने हेतु 5/18 से गुणा करें).",
        studyNotesEn = "• Average = Sum of observations ÷ Number of observations.\n• Profit % = (Profit ÷ Cost Price) × 100.\n• Simple Interest = (P × R × T) ÷ 100.\n• Speed = Distance ÷ Time (multiply km/h by 5/18 for m/s).",
        iconKey = "calculate",
      ),
      testTitleMr = "गणित व बुद्धिमत्ता — २० गुण चाचणी १",
      testTitleHi = "गणित और तर्कशक्ति — 20 अंक टेस्ट 1",
      testTitleEn = "Maths & Reasoning — 20 Marks Test 1",
      initialStatus = TestPaperEntity.STATUS_DRAFT,
      questions = SeedQuestionsMathAndEnglish.mathReasoningQuestions,
    ),
    SeedSubjectBundle(
      subject = SubjectEntity(
        nameMr = "इंग्रजी व्याकरण",
        nameHi = "अंग्रेजी व्याकरण",
        nameEn = "English Grammar",
        descriptionMr = "Tenses, Articles, Prepositions, Active-Passive Voice & Vocabulary",
        descriptionHi = "Tenses, Articles, Prepositions, Active-Passive Voice और शब्दावली",
        descriptionEn = "Tenses, Articles, Prepositions, Active-Passive Voice & Vocabulary",
        studyNotesMr = "• Articles: 'A' व्यंजन उच्चारापूर्वी, 'An' स्वर उच्चारापूर्वी, तर 'The' विशिष्ट नामापूर्वी वापरतात.\n• Passive Voice मध्ये नेहमी मुख्य क्रियापदाचे तिसरे रूप (V3) वापरले जाते.\n• 'Since' निश्चित वेळेसाठी (point of time) तर 'For' कालावधीसाठी (period of time) वापरतात.",
        studyNotesHi = "• Articles: व्यंजन ध्वनि से पहले 'A', स्वर ध्वनि से पहले 'An' और निश्चित संज्ञा से पहले 'The' का प्रयोग होता है.\n• Passive Voice में हमेशा क्रिया के तीसरे रूप (V3) का उपयोग होता है.\n• 'Since' निश्चित बिंदु और 'For' समय अवधि के लिए प्रयुक्त होता है.",
        studyNotesEn = "• Articles: 'A' before consonant sound, 'An' before vowel sound, 'The' for specific nouns.\n• Passive Voice always uses the Past Participle (V3) form of the verb.\n• Use 'Since' for a point in time and 'For' for a duration of time.",
        iconKey = "menu_book",
      ),
      testTitleMr = "इंग्रजी व्याकरण — २० गुण चाचणी १",
      testTitleHi = "अंग्रेजी व्याकरण — 20 अंक टेस्ट 1",
      testTitleEn = "English Grammar — 20 Marks Test 1",
      initialStatus = TestPaperEntity.STATUS_DRAFT,
      questions = SeedQuestionsMathAndEnglish.englishGrammarQuestions,
    ),
    SeedSubjectBundle(
      subject = SubjectEntity(
        nameMr = "चालू घडामोडी",
        nameHi = "समसामयिकी",
        nameEn = "Current Affairs",
        descriptionMr = "राष्ट्रीय-आंतरराष्ट्रीय घडामोडी, क्रीडा, विज्ञान आणि शासन योजना",
        descriptionHi = "राष्ट्रीय-अंतरराष्ट्रीय घटनाएं, खेल, विज्ञान और सरकारी योजनाएं",
        descriptionEn = "National & International Events, Sports, Science & Governance",
        studyNotesMr = "• इस्रो (ISRO) मुख्यालय: बेंगळुरू; चांद्रयान-३ ने चंद्राच्या दक्षिण ध्रुवावर यशस्वी लँडिंग केले.\n• भारताची घटनात्मक संस्था व प्रमुख पदे, राष्ट्रीय दिन आणि आंतरराष्ट्रीय संघटनांचे मुख्यालय स्पर्धा परीक्षेत वारंवार विचारले जातात.\n• नीती आयोग (NITI Aayog) स्थापना: १ जानेवारी २०१५.",
        studyNotesHi = "• इसरो (ISRO) मुख्यालय: बेंगलुरु; चंद्रयान-3 ने चंद्रमा के दक्षिणी ध्रुव पर सफल लैंडिंग की.\n• प्रमुख संवैधानिक पद, राष्ट्रीय दिवस और अंतरराष्ट्रीय संगठनों के मुख्यालय परीक्षा में अक्सर पूछे जाते हैं.\n• नीति आयोग की स्थापना: 1 जनवरी 2015.",
        studyNotesEn = "• ISRO HQ: Bengaluru; Chandrayaan-3 achieved historic soft landing near the Lunar South Pole.\n• NITI Aayog was formed on 1 January 2015 replacing the Planning Commission.\n• Key national days, constitutional bodies, and global headquarters are high-yield exam topics.",
        iconKey = "newspaper",
      ),
      testTitleMr = "चालू घडामोडी — २० गुण चाचणी १",
      testTitleHi = "समसामयिकी — 20 अंक टेस्ट 1",
      testTitleEn = "Current Affairs — 20 Marks Test 1",
      initialStatus = TestPaperEntity.STATUS_DRAFT,
      questions = SeedQuestionsCurrentAffairs.currentAffairsQuestions,
    ),
  )
}
