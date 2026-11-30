# 0005. Exercise screen, layout, and ink invariants of the minimal app

- Status: accepted
- Date: 2026-11-30

## Context

The minimal app ships the first working exercise flow: generated column arithmetic, a cell grid,
tap-to-enlarge cells, and pen input with per-author ink layers. The implementation plan pinned
several invariants with tests. This record keeps the ones that outlive the feature branch.

## Decision

- Layout is computed in a logical coordinate system of 1080x1600 (`ExerciseViewModel.LOGICAL_WIDTH`
  and `LOGICAL_HEIGHT`); the screen scales it to the device. Every cell id is prefixed with the
  exercise index (`ex<index>-...`), so ink stored under a cell id never shows up in another
  exercise.
- Cell boxes are placed with dp offsets and a dp based scale, while the Canvas that draws strokes
  and the result line works in pixels and computes its own pixel based scale from the canvas size.
  The two scales are never mixed in one drawing pass.
- Stroke points are stored normalized to 0..1 inside their cell and mapped into the cell rect in
  canvas pixels when drawn. Points outside the canvas are clipped and never recorded
  (`clipToBounds`).
- The result row has one field more than the widest operand, leaving room for a final carry, and
  the helper row has one cell per result field. The layout is deterministic for the same input.
- The generator never produces a negative subtraction (minuend >= subtrahend) and caps
  multiplication results at `maxResult`. The first drop generates addition and subtraction only;
  multiplication stays implemented but off by default. One worksheet holds 10 exercises.
- Correction controls (pen author switch, clear layer) live inside the enlarged cell dialog,
  because the dialog blocks the rest of the UI. The top bar holds only the next-exercise button.
- State lives in memory only: no persistence, no network, and the manifest sets
  `allowBackup=false`, so no child data leaves the device.

## Consequences

The grid and the ink canvas stay aligned at any screen size, and ink from one exercise cannot
leak into the next. The generator guarantees make the exercises safe to hand to children without a
separate validation pass. Keeping all state in memory keeps the first drop simple; persistence and
on-device recognition slot in later behind the `InkStore` and `Recognizer` ports without changing
the exercise flow.
