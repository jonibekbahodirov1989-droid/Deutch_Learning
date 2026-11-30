# Content Guide – adding your own lessons

All learning content is plain JSON in `app/src/main/assets/content/`, and audio is in
`app/src/main/assets/audio/`. Replace or edit the files, rebuild, and the app updates.
**No Kotlin code changes are needed.**

| File | What it holds |
|---|---|
| `topic_01.json` … `topic_24.json` | One B1 grammar topic each (theory + exercises). Any `topic_NN.json` file is picked up automatically, so you can also add `topic_25.json`. |
| `horen_a2.json` | All A2 listening tracks. |
| `../audio/*.mp3` / `*.ogg` | Audio clips referenced by `audio_file`. |

If a file has a JSON mistake, the app does not crash: the topic shows a red card with the
error message (usually a missing comma or quote). Comments (`// …`) and trailing commas are allowed.

## Text formatting (works in every text field)

| Write | Shows as |
|---|---|
| `**wichtig**` | **bold** |
| `*Beispiel*` | *italic* |
| `` `als` `` | highlighted German keyword |
| a line starting with `- ` | bullet point (in `body`) |
| an empty line (`\n\n`) | new paragraph (in `body`) |

## Grammar topic

```json
{
  "id": 1,
  "title": "`als` & `immer wenn`",
  "category": "Connectors",
  "level": "B1",
  "summary": "Optional one-line intro shown above the theory.",
  "placeholder": false,
  "theory_blocks": [ ... ],
  "exercises": [ ... ]
}
```

`placeholder: true` shows a "content coming soon" banner. Set it to `false` when the topic is final.

### Theory block

Every field is optional; use what you need.

```json
{
  "heading": "When to use `als` vs. `immer wenn`",
  "body": "Use `als` for a **single event**.\n\n- bullet one\n- bullet two",
  "callout": { "type": "tip", "title": "Memory trick", "text": "Once → `als`." },
  "table_headers": ["Connector", "Example"],
  "comparison_table": [
    { "left": "als (once in past)", "right": "Als ich 10 war, wohnte ich in Taschkent." }
  ],
  "examples": ["**Als** ich nach Hause **kam**, …"]
}
```

`callout.type` is `"tip"` (yellow), `"info"` (green) or `"warning"` (red).

## Exercise types

Every exercise needs a unique `id` (across the whole app – progress and the mistakes queue are
stored by id) and a `type`. `explanation` (shown after answering) and `hint` (shown before) are optional.

Answer checking ignores upper/lower case, extra spaces and a final `.`/`!`/`?`.
Use `|` to allow several correct answers: `"answer": "deshalb|deswegen|darum|daher"`.
You can also list extra spellings in `"accepted_answers": ["..."]`.

### 1. `multiple_choice`
```json
{ "id": "t1_q3", "type": "multiple_choice",
  "prompt": "___ ich ein Kind war, hatte ich einen Hund.",
  "options": ["Als", "Wenn", "Wann"],
  "answer": "Als",
  "explanation": "Childhood = one period in the past." }
```

### 2. `fill_blank`
Write the gap as `___` (three or more underscores). The ä ö ü ß bar appears automatically.
```json
{ "id": "t1_q1", "type": "fill_blank",
  "prompt": "___ ich gestern nach Hause kam, schliefen alle schon.",
  "answer": "Als",
  "word_bank": ["als", "wenn", "wann"],
  "explanation": "Single event in the past requires 'als'." }
```
`word_bank` is optional (tappable words). Several gaps → use `answers`, one per gap in order:
```json
"prompt": "___ sie anrief, war ich weg. ___ sie anruft, bin ich nie da!",
"answers": ["Als", "Immer wenn|Wenn"]
```

### 3. `sentence_builder`
List the chips **in the correct order**; the app shuffles them. `answer` is the full sentence
(chips joined with spaces).
```json
{ "id": "t1_q2", "type": "sentence_builder",
  "prompt": "Build the sentence:",
  "words": ["Immer wenn", "ich", "Zeit", "habe,", "lese", "ich", "ein Buch."],
  "answer": "Immer wenn ich Zeit habe, lese ich ein Buch." }
```

### 4. `matching`
List the **correct** pairs; the app shuffles the right column.
```json
{ "id": "t1_q5", "type": "matching",
  "prompt": "Match each connector with its rule.",
  "pairs": [
    { "left": "`als`", "right": "one event in the past" },
    { "left": "`immer wenn`", "right": "repeated events" }
  ] }
```

## Listening tracks (`horen_a2.json`)

```json
{
  "tracks": [
    {
      "id": "horen_01",
      "title": "Im Café bestellen",
      "level": "A2",
      "description": "Optional subtitle",
      "audio_file": "audio/a2_01_cafe.mp3",
      "transcript": "Line one.\nLine two.",
      "glossary": { "möchte": "xohlayman / would like", "mit Milch": "sut bilan / with milk" },
      "questions": [ { "id": "h1_q1", "type": "multiple_choice", "...": "..." } ]
    }
  ]
}
```

- `glossary` keys can be single words or short phrases (up to 3 words). They are matched
  case-insensitively and highlighted in the transcript. Write `"uzbek / english"` to get two labelled lines.
- `questions` use the same four exercise types as grammar topics.
- Until the `.mp3` exists, the player offers a fallback that reads the transcript with the
  tablet's German text-to-speech voice.
