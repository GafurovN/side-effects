# SideEffectsLab — Seminar 10 Practice Class Work

**Course**: Android App Development — Jetpack Compose Side-effects  
**Project**: `SideEffectsLab` (`com.example.specialkeywords`)

---

## 📋 Overview

This repository contains the complete implementation and theory answers for **Seminar 10: Jetpack Compose Side-effects**. 

The work is divided into two parts:
- **Part A: Theory Questions & Code Reading** (Questions 1–19 solved with detailed explanations)
- **Part B: Hands-on Tasks** (Tasks 1–6 implemented as interactive screens in an Android Studio Jetpack Compose app)

---

## 🎯 Part A: Theory Questions & Code Reading

### Question 1: Definition of Side-effects & ViewModel Data Loading
- **What is a Side-Effect?**  
  A side-effect is any operation that changes the state of the app outside the scope of a composable function (e.g., global state mutations, network requests, database operations, writing files, logging analytics).
- **Why the Composable Body is Dangerous:**  
  Composables execute during the composition phase. They can run on every frame during animations, out of order, or across threads. If inputs change mid-composition, the current composition attempt is cancelled and restarted. Direct calls in the body execute on every attempt (including discarded ones), multiplying API calls and corrupting analytics.
- **Definition of 'Effect' (Key Term):**  
  An effect is a composable function that does not emit UI nodes directly, but instead executes side-effects in a controlled, lifecycle-aware manner (e.g., after successful composition commit or bound to the presence in the Composition tree).
- **Why Data Loading Belongs in ViewModel:**  
  Under Unidirectional Data Flow (UDF), ViewModel owns business logic and async operations across configuration changes. Composables should only observe state emitted by ViewModel and send user actions.

---

### Question 2: Compose Effect API Selection Matrix

| Need / Use Case | API Choice |
| :--- | :--- |
| Call a suspend function while the composable is in the Composition | **`LaunchedEffect`** |
| Launch a coroutine from a callback such as `onClick` | **`rememberCoroutineScope`** |
| Read the latest value inside an effect without restarting it | **`rememberUpdatedState`** |
| Register a listener and remove it afterwards | **`DisposableEffect`** |
| Publish Compose state to code Compose does not manage | **`SideEffect`** |
| Turn Flow, LiveData or RxJava into Compose State | **`produceState`** |
| Recompose less often than the input changes | **`derivedStateOf`** |
| Turn Compose State into a Flow | **`snapshotFlow`** |

---

### Question 3: LaunchedEffect Lifecycle & Cancellation
1. **When does the effect start?**  
   `LaunchedEffect` starts immediately when the composable enters the Composition hierarchy.
2. **What happens when `pulseRateMs` changes from 3000 to 1000?**  
   The existing coroutine is cancelled immediately, and a new coroutine is launched with `pulseRateMs = 1000L`.
3. **Leaving Composition & `isActive` check:**  
   Leaving Composition cancels the coroutine job. `isActive` is a property on `CoroutineScope` checking if the job is active. Cancellation interrupts `delay()` or `animateTo()`, throwing `CancellationException` and stopping the `while` loop. In the MiniComposition model, `effect(100)` is marked cancelled.

---

### Question 4: LaunchedEffect(true) & Dynamic Keys
- **Why `LaunchedEffect(true)` is Suspicious:**  
  Passing a constant key like `true` or `Unit` means the effect will run ONLY ONCE when entering Composition and will NEVER restart. If `userId` updates later (e.g., switching user accounts), the effect will not re-run, causing stale state or missed network requests.
- **Appropriate Constant Key Use Case:**  
  A constant key (`true` or `Unit`) is appropriate ONLY when work is strictly tied to initial screen entry and must run exactly once (such as a 2-second splash screen timer or one-time screen launch event).
- **Corrected Code:**
  ```kotlin
  LaunchedEffect(userId) {
      api.sendHello(userId)
  }
  ```

---

### Question 5: LaunchedEffect in Callbacks & rememberCoroutineScope
- **Why `LaunchedEffect` Can't Be Called in Callbacks:**  
  `LaunchedEffect` is a `@Composable` function. `@Composable` functions can only be invoked from within other `@Composable` functions. Callbacks like `onClick: () -> Unit` are non-composable lambda contexts.
- **`rememberCoroutineScope` Lifetime:**  
  Returns a `CoroutineScope` bound to the point in composition where it's called. When the composable leaves Composition, active coroutines launched by this scope are automatically cancelled.
- **Corrected Code:**
  ```kotlin
  val scope = rememberCoroutineScope()
  Button(onClick = {
      scope.launch {
          snackbarHostState.showSnackbar("Hi")
      }
  }) { Text("Show Snackbar") }
  ```
- **Why `showSnackbar` Being Suspend Matters:**  
  `showSnackbar` suspends while waiting for user interaction or dismiss timeout, requiring an active CoroutineScope context.
- **API Choice Rule:**  
  Use `LaunchedEffect` for work driven by composition entry/state ("work that starts because screen appeared"), and `rememberCoroutineScope` for work driven by user interactions ("work that starts because user clicked a button").

---

### Question 6: LandingScreen Stale Lambdas & rememberUpdatedState
- **Why Effect Calls Stale Lambda:**  
  `LaunchedEffect(true)` runs once on entry and captures the initial `onTimeout` lambda reference in its closure. If the parent recomposes and passes a new `onTimeout` lambda instance, the running coroutine still holds the old captured reference.
- **How `rememberUpdatedState` Solves This:**  
  `rememberUpdatedState(onTimeout)` returns a `State<() -> Unit>` reference that updates its internal value on every recomposition without triggering `LaunchedEffect` to restart. The coroutine reads `currentOnTimeout()`, invoking the newest lambda reference.
- **Why `onTimeout` Key is Wrong:**  
  If `onTimeout` were used as the key (`LaunchedEffect(onTimeout)`), every time the parent recomposes with a new lambda instance, the 2-second timer coroutine would be cancelled and restarted from 0, preventing the splash screen from ever finishing!

---

### Question 7: DisposableEffect & Memory Leaks
- **Why Cleanup is Needed / Leak:**  
  `addObserver` attaches a strong reference inside `LifecycleOwner`. If the observer is not removed when the composable leaves Composition, the observer (and any composable scope captured by it) remains in memory, causing a memory leak.
- **`onDispose` Rule:**  
  `onDispose` MUST be the final statement inside a `DisposableEffect` block. Failing to include `onDispose` results in a compilation error. An empty `onDispose {}` is bad practice because if no cleanup is needed, `LaunchedEffect` or `SideEffect` should be used instead.
- **Corrected Code:**
  ```kotlin
  DisposableEffect(lifecycleOwner) {
      val observer = LifecycleEventObserver { _, event -> /* log event */ }
      lifecycleOwner.lifecycle.addObserver(observer)
      onDispose {
          lifecycleOwner.lifecycle.removeObserver(observer)
      }
  }
  ```

---

### Question 8: MiniDisposable Model Tracing
- **Console Output (4 lines):**
  ```
  A.addObserver(observer)
  A.removeObserver(observer)
  B.addObserver(observer)
  B.removeObserver(observer)
  ```
- **Explanation:**
  - `screen("A"); screen("A")`: Key ("A") does not change on second call, so effect does not restart -> Prints 1 line (`A.addObserver`).
  - `screen("B")`: Key changes from "A" to "B". The OLD effect is disposed FIRST (`A.removeObserver(observer)`), then the NEW effect is added (`B.addObserver(observer)`).
  - `comp.leave()`: Leaves composition, disposing active effect (`B.removeObserver(observer)`).

---

### Question 9: SideEffect Timing & Attempt Model
- **When Does `SideEffect` Run?**  
  `SideEffect` runs after EVERY successful composition commit to the layout tree.
- **Direct Call in Body vs Discarded Composition:**  
  Direct calls in the body execute during the composition phase. If composition fails or is discarded (e.g. state updated mid-frame), the body executed but UI was never committed. Direct calls leave side-effects for discarded attempts.
- **Attempt Model Comparison:**
  - Direct call (`commits=false`): Executed (Dangerous!)
  - `SideEffect` (`commits=false`): NOT executed
  - `SideEffect` (`commits=true`): Executed after successful commit
- **Does `SideEffect` Take Keys?**  
  No, `SideEffect` has no key parameters.

---

### Question 10: produceState Operation & Conflation
- **What `produceState` Does:**  
  Launches a coroutine scoped to Composition that can push values into a returned Compose `State<T>`.
- **Lifecycle:**  
  Starts when entering Composition (or key changes) and is cancelled when leaving Composition.
- **State Conflation:**  
  Compose `State` checks structural equality (`!=`). Emitting the exact same value multiple times is conflated by Compose, preventing redundant recompositions.
- **Naming Rule:**  
  Composables emitting UI nodes start with an uppercase letter (`ProfileScreen`), whereas composables returning values or State start with a lowercase letter (`loadNetworkImage`).

---

### Question 11: Custom myProduceState Implementation
- **Implementation:**
  ```kotlin
  @Composable
  fun <T> myProduceState(
      initialValue: T,
      key: Any?,
      producer: suspend MutableState<T>.() -> Unit
  ): State<T> {
      val state = remember { mutableStateOf(initialValue) }
      LaunchedEffect(key) {
          state.producer()
      }
      return state
  }
  ```
- **Explanation:** Under the hood, `produceState` bridges `remember` and `LaunchedEffect`. When `key` changes, `LaunchedEffect` cancels the active producer coroutine and launches a new one with the updated key.

---

### Question 12: derivedStateOf Scroll Optimization
- **Why Direct Read Causes Unnecessary Recompositions:**  
  Directly reading `listState.firstVisibleItemIndex > 0` causes the reading composable to observe `firstVisibleItemIndex`. Every single index change (0->1->2->3->4...) triggers a recomposition of the parent composable.
- **How `derivedStateOf` Solves It:**  
  `derivedStateOf` derives a Boolean condition (`index > 0`). It only triggers recomposition when the derived result value toggles (`false` -> `true` or `true` -> `false`).
- **Why Wrapped in `remember`:**  
  `derivedStateOf` must be wrapped in `remember` so the same derived state object is preserved across recompositions.
- **Recomposition Count Calculation for `[0, 0, 1, 2, 3, 4, 5, 3, 1, 0]`:**
  - Direct Read: State changes 9 times across indices -> **9 recompositions**.
  - `derivedStateOf`: State evaluates to `[false, false, true, true, true, true, true, true, true, false]`. The output boolean toggles twice (false->true at 1, true->false at 0). Initial emission + 2 value changes = **3 recompositions total**.

---

### Question 13: derivedStateOf Misuse & Overhead
- **Why `derivedStateOf` is Pure Overhead Here:**  
  `firstName` and `lastName` change only when the user types a character. The output `fullName` changes at the exact same frequency as the inputs. Using `derivedStateOf` adds unnecessary calculation wrapper overhead without saving any recompositions.
- **Corrected Version:**  
  `val fullName = "$firstName $lastName"`
- **Criterion for Using `derivedStateOf`:**  
  Use `derivedStateOf` ONLY when an input state changes MORE FREQUENTLY than the derived result state (e.g. scroll offset changing 100 times vs visibility threshold changing once).
- **Lecture Caution:** Do NOT use `derivedStateOf` when inputs and result update at the same rate!

---

### Question 14: Voice Waveform derivedStateOf Cases
- **When to Use `derivedStateOf`:**  
  When audio playback position/timestamp state updates rapidly (e.g. 60 FPS), but the derived visual state (e.g. active amplitude bar index) updates far less frequently.
- **3 Cases NOT to Use `derivedStateOf`:**
  1. *Precomputed Amplitudes*: Array data is already calculated statically; there are no high-frequency state reads to derive from.
  2. *Static Waveform*: UI does not react to dynamic state changes.
  3. *Updated manually with LaunchedEffect or animate**: Compose animation framework already manages frame updates optimized at the graphics layer without extra state wrappers.

---

### Question 15: snapshotFlow Step-by-Step Tracing
- **What `snapshotFlow` Does:**  
  Converts Compose `State` readings into a cold Kotlin `Flow`. It runs when collected and emits new values whenever observed Compose state changes.
- **Pipeline Operators:**
  - `map { index -> index > 0 }`: Maps raw integer index to Boolean condition.
  - `distinctUntilChanged()`: Filters out consecutive duplicate emissions.
  - `filter { it == true }`: Emits only when result is true.
- **Why `collect` is in `LaunchedEffect`:**  
  `Flow.collect` is a suspending call and must run inside a coroutine.
- **Step-by-Step Tracing for `[0, 0, 1, 2, 5, 3, 0, 0, 1, 4]`:**
  - Input Indices: `0, 0, 1, 2, 5, 3, 0, 0, 1, 4`
  - Map (>0): `F, F, T, T, T, T, F, F, T, T`
  - Distinct: `F, T, F, T`
  - Filter (true): `T` (at first 1), `T` (at second 1)  
  -> **Exactly 2 analytics events sent!**

---

### Question 16: Key Selection Table Prediction

| Keys | Restarts | Classification | Reason |
| :--- | :---: | :--- | :--- |
| `keys = []` | 0 | **WRONG** | Runs once; captures stale owner ("A") and stale tick. |
| `keys = [owner]` | 1 | **RIGHT** | Restarts on tick 3 when owner changes ("A" -> "B"). |
| `keys = [owner, tick]` | 3 | **INEFFICIENT** | Restarts on ticks 2, 3, 4 (every single tick update). |

---

### Question 17: HomeScreen Effect Keys & Rules
- **Which Variables MUST Be Keys?**  
  `lifecycleOwner` MUST be an effect key.
- **Which Variables MUST NOT Be Keys?**  
  `currentOnStart` and `currentOnStop` (created via `rememberUpdatedState`) MUST NOT be keys.
- **Why `currentOnStart`/`currentOnStop` Are Not Keys:**  
  `rememberUpdatedState` holds a reference to the latest lambda without triggering effect restarts.
- **Problem if `lifecycleOwner` Is Not a Key:**  
  If `lifecycleOwner` changes and is not a key, the observer remains registered on the old/destroyed lifecycle owner and fails to listen to the new one.
- **Lecture Key Point Rule:**  
  Include a variable as an effect key IF AND ONLY IF the effect needs to be cancelled and re-executed when that variable changes.

---

### Question 18: ChatScreen Bug Hunting & Corrections
- **4 Bugs Identified:**
  1. *Bug 1*: `viewModel.markOpened(userId)` in body -> Direct side-effect in composable body! Runs on every recomposition/attempt. Should be inside `LaunchedEffect(userId)`.
  2. *Bug 2*: `LaunchedEffect(true) { delay(5000); onClose() }` -> Uses constant key `true`. If `onClose` changes, executes stale lambda instance. Needs `rememberUpdatedState(onClose)`.
  3. *Bug 3*: `DisposableEffect(owner)` missing `onDispose` block -> Causes compile error and memory leak (observer added but never removed).
  4. *Bug 4*: `LaunchedEffect(Unit)` inside `onClick` callback -> `@Composable` function called in non-composable callback context. Should use `rememberCoroutineScope()`.
- **Corrected Code:**
  ```kotlin
  @Composable
  fun ChatScreen(userId: String, onClose: () -> Unit) {
      val scope = rememberCoroutineScope()
      val owner = LocalLifecycleOwner.current
      val currentOnClose by rememberUpdatedState(onClose)

      // Fix 1: LaunchedEffect for userId load
      LaunchedEffect(userId) {
          viewModel.markOpened(userId)
      }

      // Fix 2: Splash timer with updated state
      LaunchedEffect(Unit) {
          delay(5000)
          currentOnClose()
      }

      // Fix 3: DisposableEffect with onDispose
      DisposableEffect(owner) {
          val observer = LifecycleEventObserver { _, _ -> }
          owner.lifecycle.addObserver(observer)
          onDispose {
              owner.lifecycle.removeObserver(observer)
          }
      }

      // Fix 4: CoroutineScope in onClick
      Button(onClick = {
          scope.launch { send() }
      }) { Text("Send") }
  }
  ```

---

### Question 19: Summary Table of 8 APIs & Real Usage Examples

| API | Runs | Cleanup | Restarts On | Real-World Example |
| :--- | :--- | :--- | :--- | :--- |
| **`LaunchedEffect`** | Upon entering Composition | Coroutine cancelled | Key changes | Fetching user profile from network when screen opens (`LaunchedEffect(userId)`). |
| **`rememberCoroutineScope`** | Called in callback | Scope cancelled on leave | N/A (remembered) | Triggering a Snackbar or smooth scroll to top when tapping a FAB. |
| **`rememberUpdatedState`** | On recomposition | N/A | N/A (updates ref) | Passing an `onTimeout` callback to a timer effect without resetting the timer on parent recompositions. |
| **`DisposableEffect`** | Upon entering Composition | `onDispose` block runs | Key changes or leaves comp | Registering a broadcast receiver, location listener, or SensorEventListener and unregistering in `onDispose`. |
| **`SideEffect`** | After committed recomposition | N/A | Every committed recomposition | Syncing Compose state with a legacy non-managed library (e.g. updating Analytics user properties or custom View properties). |
| **`produceState`** | Upon entering Composition | Coroutine cancelled | Key changes | Converting a Firebase real-time database listener or async network resource into Compose State. |
| **`derivedStateOf`** | During state calculation | N/A | Input state changes | Calculating whether a LazyColumn is scrolled past threshold to toggle FAB visibility. |
| **`snapshotFlow`** | When collected | Flow collection cancelled | Input Compose state changes | Observing Compose list scroll state to send analytics events to Firebase. |

---

## 🛠️ Part B: Hands-on Tasks Implementation

The Android application implements 6 interactive screens, one for each seminar task.

### Task 1: Splash Screen (`Task1SplashScreen.kt`)
- **Implementation**: `LandingScreen` takes `onTimeout: () -> Unit`. The parent composable runs a coroutine incrementing `version` state every 500 ms (`v0`, `v1`, `v2`, ...).
- **Comparison**:
  - *Direct Lambda*: `LaunchedEffect(true) { delay(2000); onTimeout() }` -> prints stale version `v0`.
  - *rememberUpdatedState*: `val currentOnTimeout by rememberUpdatedState(onTimeout); LaunchedEffect(true) { delay(2000); currentOnTimeout() }` -> prints latest version `v4`.
- **Key Reset Variant**: `LaunchedEffect(onTimeout)` cancels and restarts the 2-second timer every 500 ms, preventing the splash screen from ever completing.

### Task 2: Snackbar Button (`Task2SnackbarScreen.kt`)
- **Implementation**: `Scaffold` + `SnackbarHost` + `SnackbarHostState`. Button tap triggers `scope.launch { snackbarHostState.showSnackbar(...) }` using `rememberCoroutineScope()`.
- **Navigation Test**: Screen toggle simulates navigating away. When unmounted, the scope's Job is cancelled, ensuring no memory leaks or orphaned UI elements.
- **Second Tap Observation**: Tapping the button a second time while a snackbar is visible causes `SnackbarHostState` to dismiss the current snackbar immediately to present the new one.

### Task 3: Lifecycle Logger (`Task3LifecycleScreen.kt`)
- **Implementation**: `DisposableEffect(lifecycleOwner)` registers a `LifecycleEventObserver` logging `ON_START` and `ON_STOP`.
- **Cleanup**: In `onDispose`, `lifecycleOwner.lifecycle.removeObserver(observer)` is invoked and logged.
- **Verification**: Toggling the Switch 5 times produces equal counts for `addObserver` and `removeObserver`.

### Task 4: SideEffect & Analytics (`Task4SideEffectScreen.kt`)
- **Implementation**: Singleton `Analytics` object with `var userType: String`.
- **SideEffect Block**: `SideEffect { Analytics.userType = userType }` runs after every committed recomposition.
- **Logcat Output**: Verifies that `SideEffect` executes only after successful UI commits, keeping external non-managed state synchronized.

### Task 5: Scroll Optimization with derivedStateOf & snapshotFlow (`Task5ScrollScreen.kt`)
- **LazyColumn**: 100 items.
- **Floating Action Button**: "Scroll to Top" button visibility controlled by `derivedStateOf { listState.firstVisibleItemIndex > 0 }`.
- **Recomposition Comparison**: Metrics on screen show that `derivedStateOf` produces far fewer recompositions than direct state reading during fast scrolling.
- **snapshotFlow Pipeline**:
  `snapshotFlow { listState.firstVisibleItemIndex }.map { it > 0 }.distinctUntilChanged().filter { it }.collect { Analytics.sendScrolledPastFirstItemEvent() }`
  Sends exactly 1 analytics event when passing item 0.

### Task 6: produceState Network Image Loader (`Task6ProduceStateScreen.kt`)
- **Fake Repository**: `FakeImageRepository.load(url)` delays 500 ms and returns `Success` for `.png` URLs or `Error` for non-png URLs.
- **produceState**: `loadNetworkImage(url)` returns `State<NetworkResult>` with states `Loading`, `Success`, and `Error`.
- **Naming Rule**: Function uses a lowercase initial letter (`loadNetworkImage`) as it returns `State<T>`.
- **State Conflation & Cleanup**: Emitting identical URLs does not trigger recomposition due to state conflation. Unmounting the composable cancels the producer coroutine, executing the `finally` block in Logcat.

---

## 🏃 How to Build & Run

1. Open the project in **Android Studio**.
2. Run `gradle assembleDebug` or click **Run 'app'**.
3. Use the top Tab bar in the app to switch between **Part A: Theory** and **Tasks 1–6**.
4. Open **Logcat** and filter by tag `Task` (`Task1Splash`, `Task2Snackbar`, `Task3Lifecycle`, `Task4SideEffect`, `Task5Scroll`, `Task6ProduceState`) to view live execution traces.
