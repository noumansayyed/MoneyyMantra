# MoneyyMantra AI 💰

An intelligent personal finance tracker for Android that automatically reads your bank SMS messages, categorizes transactions, and lets you chat with an AI assistant about your spending — all privately on your device.

---

## Features

### 📲 Automatic Transaction Detection
- Reads bank SMS messages and parses transactions automatically
- Supports expenses, income, investments, credit card charges, and transfers
- Smart deduplication to prevent duplicate entries
- Configurable SMS scan period (1 month to all-time)

### 🤖 AI Chat Assistant (OpenAI powered)
- Ask questions about your spending in plain English
- Answers are based **only on your own transaction data** — no hallucinated numbers
- Voice input: speak your question, get a spoken reply back
- Continuous voice conversation mode (ask → hear reply → ask again)
- Short, token-efficient replies to keep API costs low
- Powered by `gpt-4o-mini` via OpenAI API

### 💬 Voice Chat
- Tap the mic button to speak your question
- AI reply is automatically read aloud
- Mic re-arms after each reply for hands-free conversation
- Tap mic again to stop the voice loop

### 📊 Spending Insights
- Monthly income vs expense summary
- Top spending categories with percentages
- Daily average spend
- Biggest expense tracking
- Most frequent merchant detection

### 🏦 Account Management
- Automatically detects multiple accounts from the same bank (by last 4 digits)
- Manual accounts for cash, investments, or unsupported banks
- Manage accounts from Settings

### 📁 Categories & Smart Rules
- Fully customizable expense and income categories
- Smart rules for automatic transaction categorization

### 💼 Budgets
- Set spending limits by category
- Track how close you are to your budget

### 🔄 Data Management
- Export backup to file or share via any app
- Import backup to restore data
- CSV export support

### 🔒 Security & Privacy
- All transaction data stays on your device
- Biometric app lock (fingerprint / face)
- Configurable lock timeout
- API key stored securely via `local.properties` — never in source code

### 🎨 Appearance
- System / Light / Dark theme support

---

## Tech Stack

| Layer | Technology |
|-------|-----------|
| Language | Kotlin |
| UI | Jetpack Compose + Material 3 |
| Architecture | MVVM + Hilt DI |
| Database | Room |
| AI Chat | OpenAI API (`gpt-4o-mini`) |
| Voice Input | Android SpeechRecognizer |
| Voice Output | Android TextToSpeech |
| HTTP | OkHttp |
| Background | WorkManager |
| Widget | Glance |

---

## Setup

### Prerequisites
- Android Studio Hedgehog or newer
- Android SDK 26+
- OpenAI API key ([get one here](https://platform.openai.com/api-keys))

### 1. Clone the repo
```bash
git clone https://github.com/your-username/moneyymantra-ai.git
cd moneyymantra-ai
```

### 2. Add your OpenAI API key
Open `local.properties` (project root) and add:
```
OPENAI_API_KEY=sk-proj-xxxxxxxxxxxxxxxx
```
> ⚠️ Never commit `local.properties` — it's in `.gitignore` by default.

### 3. Build & run
Open in Android Studio and click Run, or:
```bash
./gradlew assembleStandardDebug
```

---

## Permissions

| Permission | Purpose |
|-----------|---------|
| `READ_SMS` | Parse bank transaction messages |
| `RECEIVE_SMS` | Detect new transactions in real time |
| `RECORD_AUDIO` | Voice input for AI chat |
| `USE_BIOMETRIC` | App lock |
| `INTERNET` | OpenAI API calls |

---

## Release Process

### 1. Use Conventional Commits
```bash
git commit -m "feat: add new bank parser"
git commit -m "fix: resolve parsing error"
git commit -m "docs: update README"
```

### 2. Create a Release via GitHub Actions
1. Go to Actions → Release workflow → Run workflow
2. Select version bump type:
    - `patch` — Bug fixes (2.1.7 → 2.1.8)
    - `minor` — New features (2.1.7 → 2.2.0)
    - `major` — Breaking changes (2.1.7 → 3.0.0)
    - `auto` — Detect from commit messages

### 3. Signing Setup (one-time)
```bash
keytool -genkey -v -keystore release.keystore \
  -alias moneyymantra -keyalg RSA -keysize 2048 -validity 10000
```

Add these GitHub Secrets:
- `KEYSTORE_BASE64` — base64 encoded keystore
- `KEYSTORE_PASSWORD`
- `KEY_ALIAS`
- `KEY_PASSWORD`

The workflow will automatically build, sign, tag, and publish the release with a changelog.

---

## Project Structure

```
app/src/main/java/com/pennywiseai/tracker/
├── data/
│   ├── database/        # Room entities and DAOs
│   ├── model/           # ChatContext and data models
│   ├── repository/      # AiContextRepository, LlmRepository, etc.
│   ├── preferences/     # DataStore user preferences
│   └── backup/          # Export / import logic
├── ui/
│   ├── screens/
│   │   ├── chat/        # ChatScreen + ChatViewModel (AI chat + voice)
│   │   └── settings/    # SettingsScreen + SettingsViewModel
│   ├── components/      # Shared UI components
│   └── theme/           # Colors, typography, dimensions
├── utils/               # TokenUtils, CurrencyUtils, etc.
└── widget/              # Glance home screen widget
```

---

## Contributing

1. Fork the repo
2. Create a feature branch: `git checkout -b feat/your-feature`
3. Commit using conventional commits
4. Open a pull request

Report bugs or request bank support via [GitHub Issues](../../issues/new/choose).

---