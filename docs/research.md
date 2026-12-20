# Research notes and design links

Research was consulted before selecting learning activities and the Android architecture. It supports cautious design choices; it is not evidence that this particular app improves multiplication learning. Pages and release notes below were consulted on 2026-12-20. Android artifact compatibility should still be checked against the actual resolved AAR metadata and CI build.

## Mathematics learning

1. **Institute of Education Sciences / What Works Clearinghouse (2009), _Assisting Students Struggling with Mathematics: Response to Intervention (RtI) for Elementary and Middle Schools_.** The practice guide discusses explicit, systematic instruction, visual representations, basic-fact fluency practice, progress monitoring, and learner motivation. This informed the equal-groups/array sequence, worked strategy explanations, review tracking, and low-pressure feedback. It is a broad intervention guide, not an evaluation of MultiplyWise. [WWC guide](https://ies.ed.gov/ncee/wwc/PracticeGuide/2).
2. **National Council of Teachers of Mathematics (2023), _Procedural Fluency in Mathematics_.** NCTM describes fluency in terms of accurate, efficient, flexible use and transfer, and argues for connecting concepts and procedures. The app therefore includes representations and strategy choice alongside recall, and does not use speed as its only progress measure. [Position statement](https://www.nctm.org/Standards-and-Positions/Position-Statements/Procedural-Fluency-in-Mathematics/).
3. **Murray, Horner & Göbel (2025), _A Meta-analytic Review of the Effectiveness of Spacing and Retrieval Practice for Mathematics Learning_, Educational Psychology Review 37, article 75.** The meta-analysis reports a small-to-medium spacing effect versus massed practice (`g = 0.28`, 27 studies); the retrieval-versus-restudy estimate was `g = 0.18` across seven studies and its 95% confidence interval crossed zero. This supports offering spaced review as a modest, user-controllable design feature while avoiding a strong claim for retrieval practice in mathematics. It does not determine the app's exact 15-minute/day-based intervals. [DOI](https://doi.org/10.1007/s10648-025-10035-1).
4. **Dunlosky et al. (2013), _Improving Students’ Learning With Effective Learning Techniques_.** Their general learning-technique review rates practice testing and distributed practice as useful across many settings. This is broad learning research, not multiplication-specific evidence. [DOI](https://doi.org/10.1177/1529100612453266).
5. **Roediger & Karpicke (2006), _Test-enhanced learning: Taking memory tests improves long-term retention_.** This study used prose passages with college students; it is a rationale for careful retrieval opportunities, not direct arithmetic evidence. [DOI](https://doi.org/10.1111/j.1467-9280.2006.01693.x).
6. **Number Line, Math Learning Center.** The app's repeated equal jumps draw on the number line as a way to model multiplication and addition. [Resource](https://www.mathlearningcenter.org/apps/number-line).

## Android engineering and accessibility

- [Android architecture recommendations](https://developer.android.com/topic/architecture/recommendations) informed the separation of pure domain rules, a repository boundary, lifecycle-aware state, and UI. The app intentionally remains small and does not claim full adoption of every recommended library.
- [Compose adaptive layouts](https://developer.android.com/develop/ui/compose/layouts/adaptive) informed the width-based navigation change, bounded content, and scrollable multiplication grid. A real device/foldable test is still required.
- [Compose accessibility testing](https://developer.android.com/develop/ui/compose/accessibility/testing) recommends combining semantic/UI tests with manual assistive-technology checks. Instrumented semantics tests are included; TalkBack verification is not claimed.
- [Android testing fundamentals](https://developer.android.com/training/testing/fundamentals) informed the split between pure JVM domain tests and emulator instrumentation/UI tests.
- [AGP 8.13 release notes](https://developer.android.com/build/releases/agp-8-13-0-release-notes), [Android 16 SDK setup](https://developer.android.com/about/versions/16/setup-sdk), and [Compose release notes](https://developer.android.com/jetpack/androidx/releases/compose) informed the pinned build configuration. These links do not imply that API 36 is the newest Android API on the date of a future build.
- [Activity release notes](https://developer.android.com/jetpack/androidx/releases/activity) and [Lifecycle release notes](https://developer.android.com/jetpack/androidx/releases/lifecycle) are relevant to the `minSdk=21` constraint. Keep dependencies on compatible releases and let AAR metadata/build checks fail rather than silently raising the minimum API.

## How evidence was applied

- Build concept → visual model → strategy → varied practice rather than beginning with timed recall.
- Use local, transparent scheduling and progress rules that a learner can understand and ignore/change by selecting another activity.
- Keep the optional learning check non-judgmental and skippable.
- Separate implementation evidence from efficacy evidence: unit/instrumentation tests can validate code paths, not prove educational outcomes.
