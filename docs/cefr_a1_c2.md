# Zabangah — Complete Multilingual Curriculum Architecture (CEFR A1–C2)

## 1. Supported Target Languages

| Code | Language | Flag | Script & Direction | Reputable Media Sources |
| :--- | :--- | :--- | :--- | :--- |
| `en-gb` | British English | 🇬🇧 | Latin (LTR) | BBC Learning English, British Council, Oxford Learner's |
| `ar-msa` | Modern Standard Arabic (MSA) | 🇸🇦 | Arabic (RTL) | Arabic MSA Educational Open Resources |
| `fr` | French | 🇫🇷 | Latin (LTR) | TV5MONDE Apprendre le français |
| `de` | German | 🇩🇪 | Latin (LTR) | Deutsche Welle (DW) Nicos Weg / Deutsch lernen |
| `ko` | Korean (Standard South Korean) | 🇰🇷 | Hangul (LTR) | King Sejong Institute (Nuri-Sejonghakdang) |

*(Interface / Native language is separated from target learning language and supports Persian RTL, English LTR, and Arabic RTL.)*

---

## 2. Scalable Curriculum Hierarchy (`Language → CEFR Level → Unit → Lesson`)

```text
Language (en-gb | ar-msa | fr | de | ko)
└── CEFR Level (A1 | A2 | B1 | B2 | C1 | C2)
    └── Thematic Unit (20+ units per level)
        └── Lesson (10+ lessons per unit -> 200+ lessons per level per language)
            ├── id: "<lang>_<level>_u<unit>_l<lesson>"
            ├── objective: Clear measurable CEFR outcome
            ├── vocabulary[]: word, translation, phonetic/IPA, pos, example, exampleTranslation, synonyms[], antonyms[], topic, difficulty
            ├── grammar: language-specific rule, contrastive explanation, examples
            ├── exercises[]: multiple-choice, fill-blank, sentence-order, translation, listening, reading, writing, speaking
            ├── media: attributed educational source reference (no invented URLs)
            └── assessment: scoring rules, XP reward, spaced-repetition review tags
```

---

## 3. Language-Specific Pedagogical Rules (Not Translated English)

- **🇬🇧 British English:** British spelling (*colour, travelling, organise*), RP/standard UK phonetics (`/ˈkʌl.ə/`), UK vocabulary (*flat, lift, underground, queue*), and pragmatic register from A1 greetings to C2 academic/nuanced discourse.
- **🇸🇦 Modern Standard Arabic (MSA):** Root-and-pattern morphology (*جذر و وزن* e.g. `ك-ت-ب`), solar/lunar assimilation, nominal vs. verbal sentences (*جملة اسمية / فعلية*), gender agreement, i'rab case endings, and vowelled vs. unvowelled reading progression.
- **🇫🇷 French:** Grammatical gender (*le / la*), adjective agreement, verb conjugation groups (*-er, -ir, -re* + irregulars), liaison and elision phonetics, *tu / vous* register, and subjunctive/literary structures at B2–C2.
- **🇩🇪 German:** Three grammatical genders (*der / die / das*), four cases (Nominativ, Akkusativ, Dativ, Genitiv), V2 main-clause word order, separable verbs (*anfangen, aufstehen*), and subordinate clause verb-final placement (*weil, obwohl*).
- **🇰🇷 Korean:** Hangul Jamo composition & batchim pronunciation rules, topic/subject/object particles (*은/는, 이/가, 을/를*), speech levels & honorifics (*해요체, 합쇼체, 반말*), and Sino-Korean vs. native Korean numbers.

---

## 4. Calibrated CEFR-Aligned Adaptive Placement Assessment

- **Disclaimer:** Zabangah's placement test is a **carefully calibrated CEFR-aligned placement assessment** designed to recommend an accurate starting level (A1–C2); it is not an officially certified CEFR examination.
- **Adaptive Algorithm:** Starts at A2/B1 boundary; correct answers step difficulty up (`+1` band), incorrect answers step down (`-1` band), measuring separate sub-scores across Vocabulary, Grammar, Reading, Listening, and Writing/Structure.
- **Output:** Estimated CEFR level (A1–C2), per-skill breakdown, strengths & weaknesses, recommended starting unit, and full retake support.

---

## 5. Content Validation Rules

Automated validation (`validate-curriculum.js`) verifies:
1. All 5 languages (`en-gb`, `ar-msa`, `fr`, `de`, `ko`) are present.
2. All 6 CEFR levels (`A1` through `C2`) exist in every language.
3. No duplicate lesson IDs, missing translations, empty grammar/vocabulary fields, or invalid answer keys.
4. Every exercise has a valid `correctIndex` / `answer`, `explanation`, `skill`, and `difficulty`.
