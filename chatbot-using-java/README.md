# JavaBot — AI Chatbot (Java + Swing GUI)

A desktop chatbot built in **Java** that satisfies every requirement from Task 3:

| Requirement | How it's implemented |
|---|---|
| Java-based chatbot | Pure Java, no external libraries — runs with just the JDK |
| NLP techniques | Text normalization, tokenization, stop-word removal, keyword-overlap scoring, regex pattern extraction (e.g. detecting "my name is ...") |
| Machine learning logic or rule-based answers | Rule-based keyword matching (see "Why rule-based?" below), with unmatched questions auto-logged as future training data |
| Train the bot on FAQs | `knowledge_base.txt` is a plain-text, human-editable FAQ file — add a line, no recompiling needed |
| GUI for real-time interaction | Java Swing chat window with bubble-style messages, quick-reply buttons, a "typing..." indicator, and Enter-to-send |

## Files

```
JavaChatbot/
├── ChatBotEngine.java     # The NLP + rule-matching "brain"
├── ChatBotGUI.java        # The Swing GUI (run this one)
├── knowledge_base.txt     # Editable FAQ data — this is how you "train" the bot
└── README.md              # This file
```

When you run the bot, it will also create `unknown_questions.log` in the same
folder — every question the bot couldn't answer gets appended there, so you
can review it later and add new lines to `knowledge_base.txt`.

## How to compile and run

You need a JDK installed (Java 11+ is fine). Open a terminal in this folder:

```bash
javac ChatBotGUI.java ChatBotEngine.java
java ChatBotGUI
```

A chat window will open. Type a message and press **Enter** or click **Send**,
or click one of the quick-reply buttons (e.g. "Working hours?").

> If you're using an IDE (IntelliJ, Eclipse, VS Code with the Java extension),
> just import the folder as a project and run `ChatBotGUI.java`'s `main` method.
> Make sure `knowledge_base.txt` stays in the project's working directory
> (IntelliJ/Eclipse usually set this to the project root automatically).

## How to "train" the bot on new FAQs

Open `knowledge_base.txt`. Each line has this format:

```
keyword1,keyword2,keyword3|Response one~Response two~Response three
```

- Keywords (comma-separated) are the words the bot looks for in the user's message.
- Responses (separated by `~`) are picked at random, so replies don't feel robotic.
- Use `{name}` inside a response to insert the user's name once they've told the bot.

Example — adding a new FAQ about library timings:

```
library,library hours,library timing|The library is open from 8 AM to 8 PM, Monday to Saturday.
```

Save the file, restart the app — the bot now knows about it. No code changes needed.

## Why rule-based instead of a trained ML model?

A real statistical/ML chatbot (e.g. using word embeddings, a neural classifier,
or transformer model) needs a training dataset and an ML library, which is
beyond what plain Java offers out of the box. Instead, this project uses the
**rule-based + keyword-scoring** approach that real-world FAQ bots commonly
use, plus a self-learning log (`unknown_questions.log`) that captures every
question the bot couldn't answer. That log is exactly the kind of data you'd
feed into a real ML model later — and because `ChatBotGUI` only ever calls
`engine.getResponse(text)`, you could later swap `ChatBotEngine` for a real
ML-backed engine without touching the GUI at all.

## Ideas for extending this project

- Add more rules to `knowledge_base.txt` for your specific use case (college helpdesk, store assistant, etc.)
- Plug in a real NLP library like **Stanford CoreNLP** or **OpenNLP** for smarter parsing
- Save chat history to a file or database
- Add voice input/output with Java Speech API
- Turn it into a web chatbot using Spring Boot + a JS front-end
