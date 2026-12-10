# StockLive 📈⚡

StockLive is a high-performance, real-time stock watchlist Android application built with modern Android development best practices. It streams live price movements for top trading symbols with smooth animated visual indicators (green flash on price increase, red flash on price decrease) while maintaining zero UI stutter and minimal recompositions.

---

## 📱 App Demo & Preview

A full video recording demonstrating the real-time WebSocket price updates, flash indicators, and interactive UI components is available in the repository:
- **[▶️ Watch / Download App Demo Video (MP4)](app/assets/stocklive.mp4)**

*(Note: GitHub security sanitizes and strips HTML `<video>` tags in Markdown files. Click the link above to view or download the video recording directly from the repository.)*

---

## 🛠️ Technical Requirements & Fulfillment

| Requirement | Implementation Details | Status |
| :--- | :--- | :--- |
| **Data Stream** | Connected to public Binance WebSocket API (`wss://stream.binance.com:9443`) combining ticker streams for 5–10 trading symbols (`BTCUSDT`, `ETHUSDT`, `SOLUSDT`, `ADAUSDT`, `XRPUSDT`, `DOGEUSDT`, `AVAXUSDT`, `DOTUSDT`). | ✅ Fully Met |
| **UI & Performance** | Built with Jetpack Compose. Price updates trigger visual flashes (green/red) and rolling animations **strictly in the draw phase** (`drawWithContent`, `Animatable`) rather than recomposing the entire list, ensuring smooth 60/120fps performance. | ✅ Fully Met |
| **Architecture** | Clean Architecture / MVVM pattern with a strict separation of concerns (Presentation, Domain, and Data layers) leveraging Kotlin Coroutines and StateFlow. | ✅ Fully Met |
| **Documentation & Run Guide** | Comprehensive documentation outlining architecture, performance optimizations, and run instructions. | ✅ Fully Met |

---

## 🏛️ Architectural Overview

StockLive follows **Clean Architecture** principles combined with **MVVM**:

```
com.rishiz.stocklive/
├── data/
│   ├── remote/
│   │   ├── binance/       # Binance DTOs, Event Parsers, Stream Builder
│   │   └── websocket/     # OkHttp WebSocket DataSource & Frame mapping
│   ├── repository/        # BinanceMarketRepo with robust exponential backoff & retry
│   └── local/             # Preferences Repository (Theme & Motion settings)
├── domain/
│   ├── model/             # MarketEvent, WatchSymbol, WatchlistSnapshot, UiPreferences
│   ├── repository/        # MarketRepository interface
│   └── ObserveWatchlistUseCase.kt # Core domain business logic stream aggregator
├── presentation/
│   ├── theme/             # Material 3 Theme, WatchlistColors, Custom styling
│   └── watchlist/
│       ├── WatchlistViewModel.kt   # MVVM ViewModel exposing immutable StateFlow
│       ├── WatchlistScreen.kt      # Main dashboard & interactive watchlists
│       └── components/             # Optimized modular composables (StockRow, TickFlash, RollingPrice, etc.)
└── di/                    # Hilt Dependency Injection Modules
```

### Key Architectural Layers:
1. **Data Layer**:
   - `OkHttpWebSocketDs`: Manages low-level WebSocket connection lifecycle.
   - `BinanceMarketRepo`: Collects raw socket frames, parses JSON off the main thread via `flowOn(dispatcher)`, and implements automatic reconnection with exponential backoff (`1s`, `2s`, `4s`, `8s`, `16s`, capped at `30s`).
2. **Domain Layer**:
   - Pure Kotlin business logic and use cases (`ObserveWatchlistUseCase`).
   - Platform-agnostic domain models (`MarketEvent`, `WatchlistSnapshot`, `StockQuote`).
3. **Presentation Layer**:
   - `WatchlistViewModel`: Combines live market streams and user preferences into a single optimized `WatchlistUiState`. Uses `SharingStarted.WhileSubscribed(5_000)` to gracefully survive screen rotation while closing sockets when backgrounded.
   - Jetpack Compose UI with advanced performance optimizations.

---

## ⚡ Performance & Recomposition Optimization

High-frequency financial data streaming can easily cause UI lag or dropped frames if every price tick triggers a full composition pass. StockLive solves this via:

1. **Draw-Phase Animation (`TickFlash`)**:
   - When a price tick arrives, the direction and flash trigger ID change, but instead of recomposing text nodes or layout hierarchy, `StockRow` uses `drawWithContent` and `Animatable` to paint flash backgrounds directly on the canvas.
2. **Off-Thread Mapping & Formatting**:
   - JSON parsing (`BinanceEventParser`) and decimal/currency formatting (`PriceFormatter`) execute on background dispatchers (`@DefaultDispatcher`), leaving the Main Thread exclusively for rendering.
3. **Granular State Isolation**:
   - Immutable UI models (`StockUiModel`) with stable IDs ensure Compose skip-recomposition optimizations operate at maximum efficiency.

---

## 🚀 Instructions to Run the App

### Prerequisites
- **Android Studio**: Ladybug, Koala, or newer.
- **JDK**: Version 17 or higher.
- **Android Device / Emulator**: Running API level 24 (Nougat) or higher with active internet connection (required to connect to Binance WebSocket stream).

### Steps to Build & Run
1. Clone the repository or open the project folder in Android Studio:
   ```bash
   cd /Users/rishiz/AndroidStudioProjects/StockLive
   ```
2. Sync project with Gradle files (Android Studio will do this automatically or via the Gradle sync button).
3. Connect an Android device or start an Emulator.
4. Run the app directly from Android Studio (click the **Run** ▶️ button) or via terminal:
   ```bash
   ./gradlew app:installDebug
   ```

---

## 🤝 Key Trade-offs & Design Decisions

- **Public WebSocket Feed vs. Local Simulation**: Opted for real Binance public WebSocket API rather than a local mock ticker to demonstrate real-world resilience, network error handling, reconnection backoff logic, and asynchronous streaming.
- **Draw-Phase vs. Composable State for Flashes**: Chosen canvas-based drawing for tick flashes to eliminate unnecessary layout and composition overhead during rapid multi-symbol price updates.
