package com.example.specialkeywords

data class SeminarQuestion(
    val id: Int,
    val title: String,
    val context: String,
    val taskPrompt: String,
    val answer: String
)

object SeminarData {
    val questions = listOf(
        SeminarQuestion(
            id = 1,
            title = "Question 1: Definition of Side-effects & ViewModel Data Loading",
            context = "Context: A developer calls viewModel.loadProfile() and analytics.log(\"opened\") at the top of the ProfileScreen composable body. When an animation runs on the screen, the requests and log entries multiply.",
            taskPrompt = "Task: Define a side-effect. Why is the composable body a dangerous place for side-effects: under what conditions can recomposition run many times, or be discarded and restarted? State the lecture's definition of an 'effect' (Key Term) in your own words, and explain why data loading belongs in the ViewModel (unidirectional data flow).",
            answer = """
            • What is a Side-Effect?
              A side-effect is any change to the state of the application that happens outside the scope of a composable function (e.g., mutating global variables, network calls, database operations, writing to disk, or triggering analytics).

            • Why Composable Body is Dangerous:
              Composable functions can execute on every single frame during animations, out of order, or across multiple threads. Furthermore, if inputs change mid-composition, the current composition attempt is discarded and restarted from scratch. Calling `loadProfile()` or `analytics.log()` directly in the body causes those side-effects to run repeatedly on every attempt (including discarded ones), multiplying API calls and duplicate log entries.

            • Definition of an 'Effect' (Key Term):
              An effect is a composable function that does not emit UI nodes directly, but instead executes side-effects in a controlled, lifecycle-aware manner (e.g., after a successful composition commit, or scoped to the composable's presence in the Composition tree).

            • Why Data Loading Belongs in ViewModel:
              Under Unidirectional Data Flow (UDF), business logic and async data fetching belong in the ViewModel. The ViewModel outlives individual composable lifecycle events (such as configuration changes or screen animations). The composable should only observe UI state emitted by the ViewModel and send user actions/events back.
            """.trimIndent()
        ),
        SeminarQuestion(
            id = 2,
            title = "Question 2: Compose Effect API Selection Matrix",
            context = "Context: The team cannot tell the eight Compose effect APIs apart and uses LaunchedEffect in every situation.",
            taskPrompt = "Task: Fill in the right-hand column: which API fits each need?",
            answer = """
            Need / Use Case                                         | API
            ------------------------------------------------------- | ----------------------
            call a suspend function while composable is in Composition| LaunchedEffect
            launch a coroutine from a callback such as onClick      | rememberCoroutineScope
            read latest value inside an effect without restarting it| rememberUpdatedState
            register a listener and remove it afterwards            | DisposableEffect
            publish Compose state to code Compose does not manage   | SideEffect
            turn Flow, LiveData or RxJava into Compose State        | produceState
            recompose less often than the input changes             | derivedStateOf
            turn Compose State into a Flow                          | snapshotFlow
            """.trimIndent()
        ),
        SeminarQuestion(
            id = 3,
            title = "Question 3: LaunchedEffect Lifecycle & Cancellation",
            context = "Context: The composable starts a pulse animation when entering Composition with pulseRateMs (3000ms).",
            taskPrompt = "Task: (1) When does the effect start? (2) What happens when pulseRateMs changes from 3000 to 1000? (3) What happens to the while loop when the composable leaves Composition, and what does isActive check?",
            answer = """
            1. When does the effect start?
               `LaunchedEffect` starts immediately when the composable enters the Composition hierarchy for the first time.

            2. What happens when pulseRateMs changes from 3000 to 1000?
               When key `pulseRateMs` changes, the existing coroutine is cancelled immediately, and a new coroutine is launched with `pulseRateMs = 1000L`.

            3. Leaving Composition & `isActive` check:
               When the composable leaves Composition, the coroutine scope is cancelled. `isActive` is a CoroutineScope property that checks if the job is still active. Once cancelled, `delay()` or `animateTo()` throws a `CancellationException`, exiting the `while(isActive)` loop. In the MiniComposition model, `effect(100)` is marked cancelled.
            """.trimIndent()
        ),
        SeminarQuestion(
            id = 4,
            title = "Question 4: LaunchedEffect(true) & Dynamic Keys",
            context = "Context: A developer wrote `LaunchedEffect(true) { api.sendHello(userId) }` where `userId` can change.",
            taskPrompt = "Task: Why is LaunchedEffect(true) called 'as suspicious as a while(true)'? In which case is a constant key appropriate? Fix the code.",
            answer = """
            • Why `LaunchedEffect(true)` is Suspicious:
              Passing a constant key like `true` or `Unit` means the effect will run ONLY ONCE when entering Composition and will NEVER restart. If `userId` updates later (e.g., user switches accounts), the effect will not re-run, causing stale state or missed requests.

            • Appropriate Constant Key Use Case:
              A constant key (`true` or `Unit`) is appropriate ONLY when the work is strictly tied to initial screen launch and must run exactly once regardless of parameter changes (such as displaying a one-time splash screen delay or initial screen view event).

            • Corrected Code:
              LaunchedEffect(userId) {
                  api.sendHello(userId)
              }
            """.trimIndent()
        ),
        SeminarQuestion(
            id = 5,
            title = "Question 5: LaunchedEffect in Callbacks & rememberCoroutineScope",
            context = "Context: A student wrote `LaunchedEffect(Unit) { snackbarHostState.showSnackbar(\"Hi\") }` inside `onClick`.",
            taskPrompt = "Task: Why can't LaunchedEffect be called from a callback? What does rememberCoroutineScope return and what is its lifetime tied to? Fix the code and explain event vs composition work.",
            answer = """
            • Why LaunchedEffect Can't Be Called in Callbacks:
              `LaunchedEffect` is a `@Composable` function. `@Composable` functions can only be invoked from within other `@Composable` functions. Callbacks like `onClick: () -> Unit` are standard non-composable lambda contexts.

            • `rememberCoroutineScope`:
              Returns a `CoroutineScope` tied to the point in composition where it is called. Its lifetime is bound to the composable's presence in the Composition tree; if the composable leaves Composition, any active coroutine launched by this scope is automatically cancelled.

            • Corrected Code:
              val scope = rememberCoroutineScope()
              Button(onClick = {
                  scope.launch {
                      snackbarHostState.showSnackbar("Hi")
                  }
              }) { Text("Show Snackbar") }

            • Why `showSnackbar` Being Suspend Matters:
              `showSnackbar` suspends until the snackbar is dismissed or timed out. Calling it requires an active CoroutineScope.

            • Work Classification Rule:
              - Use `LaunchedEffect` for work driven by composition state ("work that starts because screen appeared").
              - Use `rememberCoroutineScope` for work driven by user interactions ("work that starts because user clicked a button").
            """.trimIndent()
        ),
        SeminarQuestion(
            id = 6,
            title = "Question 6: LandingScreen Stale Lambdas & rememberUpdatedState",
            context = "Context: LandingScreen(onTimeout) splash screen waits 2s then calls onTimeout(). Parent passes new lambda instance on recomposition.",
            taskPrompt = "Task: Why might the effect call a stale lambda? How does rememberUpdatedState solve this? Why is it wrong to make onTimeout the effect key?",
            answer = """
            • Why Effect Calls Stale Lambda:
              `LaunchedEffect(true)` runs once on entry and captures the initial `onTimeout` lambda reference in its closure. If the parent recomposes and passes a new `onTimeout` lambda instance, the running coroutine still holds the old captured reference.

            • How `rememberUpdatedState` Solves This:
              `rememberUpdatedState(onTimeout)` returns a `State<() -> Unit>` reference that updates its internal value on every recomposition without triggering `LaunchedEffect` to restart. The coroutine reads `currentOnTimeout()`, invoking the newest lambda reference.

            • Why `onTimeout` Key is Wrong:
              If `onTimeout` were used as the key (`LaunchedEffect(onTimeout)`), every time the parent recomposes with a new lambda instance, the 2-second timer coroutine would be cancelled and restarted from 0, preventing the splash screen from ever finishing!
            """.trimIndent()
        ),
        SeminarQuestion(
            id = 7,
            title = "Question 7: DisposableEffect & Memory Leaks",
            context = "Context: A screen adds a LifecycleEventObserver, but forgot to remove it and wrote no onDispose.",
            taskPrompt = "Task: Why is cleanup needed, and why does missing cleanup cause a leak? What is the onDispose rule? Fix the code.",
            answer = """
            • Why Cleanup is Needed / Leak:
              `addObserver` attaches a strong reference inside `LifecycleOwner`. If the observer is not removed when the composable leaves Composition, the observer (and any composable scope captured by it) remains referenced in memory, causing a memory leak.

            • `onDispose` Rule:
              `onDispose` MUST be the final statement inside a `DisposableEffect` block. Failing to include `onDispose` results in a compilation error. An empty `onDispose {}` is bad practice because if no cleanup is needed, `LaunchedEffect` or `SideEffect` should be used instead.

            • Corrected Code:
              DisposableEffect(lifecycleOwner) {
                  val observer = LifecycleEventObserver { _, event -> /* log event */ }
                  lifecycleOwner.lifecycle.addObserver(observer)
                  onDispose {
                      lifecycleOwner.lifecycle.removeObserver(observer)
                  }
              }
            """.trimIndent()
        ),
        SeminarQuestion(
            id = 8,
            title = "Question 8: MiniDisposable Model Tracing",
            context = "Context: Tracing MiniDisposable model for sequence: screen(\"A\"); screen(\"A\"); screen(\"B\"); comp.leave()",
            taskPrompt = "Task: Write complete console output (4 lines). Why second screen(\"A\") prints nothing, and order of cleanup vs addition when owner changes.",
            answer = """
            • Console Output (4 lines):
              1. A.addObserver(observer)
              2. A.removeObserver(observer)
              3. B.addObserver(observer)
              4. B.removeObserver(observer)

            • Explanation:
              - First `screen("A")`: Effect enters with key "A", output: `A.addObserver(observer)`.
              - Second `screen("A")`: Key ("A") is unchanged, so effect does NOT restart -> Prints nothing.
              - `screen("B")`: Key changes from "A" to "B". The OLD effect is disposed FIRST (`A.removeObserver(observer)`), then the NEW effect is added (`B.addObserver(observer)`).
              - `comp.leave()`: Composable leaves composition, disposing active effect (`B.removeObserver(observer)`).
            """.trimIndent()
        ),
        SeminarQuestion(
            id = 9,
            title = "Question 9: SideEffect Timing & Attempt Model",
            context = "Context: Analytics library must receive userType state. Developer sets it directly in composable body.",
            taskPrompt = "Task: When does SideEffect run? Why can direct call touch library in discarded composition attempt? Explain 3 attempts model. Does SideEffect take keys?",
            answer = """
            • When Does SideEffect Run?
              `SideEffect` runs after EVERY successful composition commit to the layout tree.

            • Direct Call in Body vs Discarded Composition:
              Direct calls in the body execute during the composition phase. If composition fails or is discarded (e.g. state updated mid-frame), the body executed but UI was never committed. Direct calls leave side-effects for discarded attempts.

            • Attempt Model Comparison:
              - Direct call (commits=false): Executed (Dangerous!)
              - SideEffect (commits=false): NOT executed
              - SideEffect (commits=true): Executed after successful commit

            • Does SideEffect Take Keys?
              No, `SideEffect` has no key parameters. It runs after every committed recomposition.
            """.trimIndent()
        ),
        SeminarQuestion(
            id = 10,
            title = "Question 10: produceState Operation & Conflation",
            context = "Context: Writing loadNetworkImage(url) with produceState for Loading, Success, and Error states.",
            taskPrompt = "Task: What does produceState do, and when is producer started and cancelled? Why does returned State conflate? Naming rule for value-returning composables.",
            answer = """
            • What `produceState` Does:
              `produceState` launches a coroutine scoped to Composition that can push values into a returned Compose `State<T>`.

            • Lifecycle:
              The producer coroutine starts when `produceState` enters Composition (or key changes) and is cancelled when leaving Composition.

            • State Conflation:
              Compose `State` checks equality (`!=`). Emitting the exact same value multiple times is conflated by Compose, preventing redundant recompositions.

            • Naming Rule:
              Composables that emit UI nodes start with an uppercase letter (`ProfileScreen`), whereas composables that return values or State start with a lowercase letter (`loadNetworkImage`).
            """.trimIndent()
        ),
        SeminarQuestion(
            id = 11,
            title = "Question 11: Custom myProduceState Implementation",
            context = "Context: Implementing produceState yourself using remember + mutableStateOf + LaunchedEffect.",
            taskPrompt = "Task: Implement produceState yourself (replace TODO). Why does it behave like LaunchedEffect, and what happens when key changes?",
            answer = """
            • Custom Implementation:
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

            • Behavior & Key Changes:
              Under the hood, `produceState` bridges `remember` and `LaunchedEffect`. When the key changes, `LaunchedEffect` cancels the active producer coroutine and launches a new one with the updated key.
            """.trimIndent()
        ),
        SeminarQuestion(
            id = 12,
            title = "Question 12: derivedStateOf Scroll Optimization",
            context = "Context: Scroll-to-top button redrawn whenever first visible item changes, but button only needed when index > 0.",
            taskPrompt = "Task: Why direct read causes unnecessary recomposition, how derivedStateOf solves it, why wrapped in remember. Calculate recomposition counts (9 vs 3) for [0, 0, 1, 2, 3, 4, 5, 3, 1, 0].",
            answer = """
            • Why Direct Read Causes Unnecessary Recompositions:
              Directly reading `listState.firstVisibleItemIndex > 0` causes the reading composable to observe `firstVisibleItemIndex`. Every single index change (0->1->2->3->4...) triggers a recomposition of the parent composable.

            • How `derivedStateOf` Solves It:
              `derivedStateOf` derives a Boolean condition (`index > 0`). It only triggers recomposition when the derived result value toggles (`false` -> `true` or `true` -> `false`).

            • Why Wrapped in `remember`:
              `derivedStateOf` must be wrapped in `remember` so the same derived state object is preserved across recompositions instead of being re-instantiated.

            • Recomposition Count Calculation for [0, 0, 1, 2, 3, 4, 5, 3, 1, 0]:
              - Direct Read: State changes 9 times across indices -> 9 recompositions.
              - derivedStateOf: State evaluates to [false, false, true, true, true, true, true, true, true, false]. The output boolean toggles twice (false->true at 1, true->false at 0). Initial emission + 2 value changes = 3 recompositions total.
            """.trimIndent()
        ),
        SeminarQuestion(
            id = 13,
            title = "Question 13: derivedStateOf Misuse & Overhead",
            context = "Context: Student combined `firstName` and `lastName` with derivedStateOf for `fullNameBad`.",
            taskPrompt = "Task: Why is derivedStateOf pure overhead here? Write correct version. State the criterion and Caution.",
            answer = """
            • Why `derivedStateOf` is Pure Overhead Here:
              `firstName` and `lastName` change only when the user types a character. The output `fullName` changes at the exact same frequency as the inputs. Using `derivedStateOf` adds unnecessary calculation wrapper overhead without saving any recompositions.

            • Corrected Version:
              val fullName = "${'$'}firstName ${'$'}lastName"

            • Criterion for Using `derivedStateOf`:
              Use `derivedStateOf` ONLY when an input state changes MORE FREQUENTLY than the derived result state (e.g. scroll offset changing 100 times vs visibility threshold changing once).

            • Lecture Caution:
              Do NOT use `derivedStateOf` when inputs and result update at the same rate!
            """.trimIndent()
        ),
        SeminarQuestion(
            id = 14,
            title = "Question 14: Voice Waveform derivedStateOf Cases",
            context = "Context: Voice-message waveform analyzing when derivedStateOf should be used and when not.",
            taskPrompt = "Task: Condition to use derivedStateOf vs 3 cases NOT to use it (precomputed amplitudes, static waveform, updated with LaunchedEffect/animate*). Give reason for each.",
            answer = """
            • When to Use `derivedStateOf`:
              Use it when audio playback position/timestamp state updates rapidly (e.g. 60 FPS), but the derived visual state (e.g. active amplitude bar index) updates far less frequently.

            • 3 Cases NOT to Use `derivedStateOf`:
              1. Precomputed Amplitudes: Array data is already calculated statically; there are no high-frequency state reads to derive from.
              2. Static Waveform: UI does not react to dynamic state changes.
              3. Updated manually with `LaunchedEffect` or `animate*`: Compose animation framework already manages frame updates optimized at the graphics layer without extra state wrappers.
            """.trimIndent()
        ),
        SeminarQuestion(
            id = 15,
            title = "Question 15: snapshotFlow Step-by-Step Tracing",
            context = "Context: Scroll analytics event sent when user scrolls past first item using snapshotFlow.",
            taskPrompt = "Task: What does snapshotFlow do, cold Flow definition, map/distinctUntilChanged/filter explanation, why collect in LaunchedEffect. Calculate events sent for stream [0, 0, 1, 2, 5, 3, 0, 0, 1, 4].",
            answer = """
            • What `snapshotFlow` Does:
              Converts Compose `State` readings into a cold Kotlin `Flow`. It runs when collected and emits new values whenever observed Compose state changes.

            • Pipeline Operators:
              - `map { index -> index > 0 }`: Maps raw integer index to Boolean condition.
              - `distinctUntilChanged()`: Filters out consecutive duplicate emissions.
              - `filter { it == true }`: Emits only when result is true.

            • Why `collect` is in `LaunchedEffect`:
              `Flow.collect` is a suspending call and must run inside a coroutine.

            • Step-by-Step Tracing for [0, 0, 1, 2, 5, 3, 0, 0, 1, 4]:
              - Input Indices:  0, 0, 1, 2, 5, 3, 0, 0, 1, 4
              - Map (>0):       F, F, T, T, T, T, F, F, T, T
              - Distinct:       F, T, F, T
              - Filter (true):  T (at first 1), T (at second 1)
              -> Exactly 2 analytics events sent!
            """.trimIndent()
        ),
        SeminarQuestion(
            id = 16,
            title = "Question 16: Key Selection Table Prediction",
            context = "Context: Lecture Effect model runs 3 variants while tick changes 1..4 and owner changes on tick 3 from 'A' to 'B'.",
            taskPrompt = "Task: Fill in table for keys = [], keys = [owner], keys = [owner, tick]. Identify wrong, right, and inefficient variants.",
            answer = """
            Keys               | Restarts | Classification | Reason
            ------------------ | -------- | -------------- | -----------------------------------------------------------
            keys = []          | 0        | WRONG          | Runs once; captures stale owner ("A") and stale tick.
            keys = [owner]     | 1        | RIGHT          | Restarts on tick 3 when owner changes ("A" -> "B").
            keys = [owner, tick]| 3       | INEFFICIENT    | Restarts on ticks 2, 3, 4 (every single tick update).
            """.trimIndent()
        ),
        SeminarQuestion(
            id = 17,
            title = "Question 17: HomeScreen Effect Keys & Rules",
            context = "Context: HomeScreen(lifecycleOwner, onStart, onStop) wraps callbacks in rememberUpdatedState.",
            taskPrompt = "Task: Which variables must be keys, which must not? Why currentOnStart/currentOnStop not keys? Problem if lifecycleOwner is not key. Write Key Point rule.",
            answer = """
            • Which Variables MUST Be Keys?
              `lifecycleOwner` MUST be an effect key.

            • Which Variables MUST NOT Be Keys?
              `currentOnStart` and `currentOnStop` (created via `rememberUpdatedState`) MUST NOT be keys.

            • Why `currentOnStart`/`currentOnStop` Are Not Keys:
              `rememberUpdatedState` holds a reference to the latest lambda without triggering effect restarts.

            • Problem if `lifecycleOwner` Is Not a Key:
              If `lifecycleOwner` changes and is not a key, the observer remains registered on the old/destroyed lifecycle owner and fails to listen to the new one.

            • Lecture Key Point Rule:
              Include a variable as an effect key IF AND ONLY IF the effect needs to be cancelled and re-executed when that variable changes.
            """.trimIndent()
        ),
        SeminarQuestion(
            id = 18,
            title = "Question 18: ChatScreen Bug Hunting & Corrections",
            context = "Context: ChatScreen composable code review with four effect-related bugs.",
            taskPrompt = "Task: Find the four bugs, write reason for each, and provide corrected version.",
            answer = """
            • 4 Bugs Identified:
              1. Bug 1: `viewModel.markOpened(userId)` in body -> Direct side-effect in composable body! Runs on every recomposition/attempt. Should be inside `LaunchedEffect(userId)`.
              2. Bug 2: `LaunchedEffect(true) { delay(5000); onClose() }` -> Uses constant key `true`. If `onClose` changes, executes stale lambda instance. Needs `rememberUpdatedState(onClose)`.
              3. Bug 3: `DisposableEffect(owner)` missing `onDispose` block -> Causes compile error and memory leak (observer added but never removed).
              4. Bug 4: `LaunchedEffect(Unit)` inside `onClick` callback -> `@Composable` function called in non-composable callback context. Should use `rememberCoroutineScope()`.

            • Corrected Code:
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
            """.trimIndent()
        ),
        SeminarQuestion(
            id = 19,
            title = "Question 19: Summary Table of 8 APIs & Real Usage Examples",
            context = "Context: Summary table organizing all eight APIs by when it runs, what is cleaned up, what restarts it.",
            taskPrompt = "Task: Fill in table and provide one real usage example for each API.",
            answer = """
            API                     | Runs                       | Cleanup                   | Restarts On
            ----------------------- | -------------------------- | ------------------------- | ------------------------------
            LaunchedEffect          | Upon entering Composition  | Coroutine cancelled       | Key changes
            rememberCoroutineScope  | Called in callback         | Scope cancelled on leave  | N/A (remembered across comp)
            rememberUpdatedState    | On recomposition           | N/A                       | N/A (updates state reference)
            DisposableEffect        | Upon entering Composition  | `onDispose` block runs    | Key changes or leaves comp
            SideEffect              | After committed recomposition| N/A                     | Every committed recomposition
            produceState            | Upon entering Composition  | Coroutine cancelled       | Key changes
            derivedStateOf          | During state calculation   | N/A                       | Input state changes
            snapshotFlow            | When collected             | Flow collection cancelled | Input Compose state changes

            • Real-World Examples:
              1. LaunchedEffect: Fetching user profile from network when screen opens (`LaunchedEffect(userId)`).
              2. rememberCoroutineScope: Triggering a Snackbar or smooth scroll to top when tapping a FAB (`scope.launch { listState.animateScrollToItem(0) }`).
              3. rememberUpdatedState: Passing an `onTimeout` callback to a timer effect without resetting the timer on parent recompositions.
              4. DisposableEffect: Registering a broadcast receiver, location listener, or SensorEventListener and unregistering in `onDispose`.
              5. SideEffect: Syncing Compose state with a legacy non-managed library (e.g. updating Analytics user properties or custom View properties).
              6. produceState: Converting a Firebase real-time database listener or async network resource into Compose State.
              7. derivedStateOf: Calculating whether a LazyColumn is scrolled past threshold to toggle FAB visibility.
              8. snapshotFlow: Observing Compose list scroll state to send analytics events to Firebase.
            """.trimIndent()
        )
    )
}
