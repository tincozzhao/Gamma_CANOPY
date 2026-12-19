# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Overview

FTC (FIRST Tech Challenge) robot code for the BIOBUZZ 2026-2027 season: a fork of the FTC SDK (v12.0.0) `FtcRobotController` Android project. The app runs on the robot's REV Control Hub, and OpModes are selected from the Driver Station.

- `TeamCode/`: the team's code, under `org.firstinspires.ftc.teamcode`. Nearly all changes belong here.
- `FtcRobotController/`: the upstream SDK app. Avoid editing it. Reference OpModes for SDK features are in `src/main/java/org/firstinspires/ftc/robotcontroller/external/samples`.
- `build.common.gradle` is meant to be replaced by SDK updates; put build customizations in `TeamCode/build.gradle`. SDK dependency versions are in `build.dependencies.gradle`.

## Commands

```bash
./gradlew :TeamCode:assembleDebug             # build APK -> TeamCode/build/outputs/apk/debug/TeamCode-debug.apk
./gradlew :TeamCode:compileDebugJavaWithJavac # faster compile-only check
./gradlew :TeamCode:installDebug              # deploy to a connected Control Hub
./gradlew :TeamCode:lintDebug                 # Android lint
```

There are no automated tests; behavior is verified on the robot. TeamCode compiles at Java 8 source level.

## Architecture

There are **two independent hardware layers** that map the same physical devices. Changes to device names, motor directions, or init usually need to be considered in both:

| | `common/hardware/RobotHardware` | `auto/AutoHardware` |
|---|---|---|
| Used by | TeleOp (`OpMode3`, `OpMode4`) and the `Gyro` test | Autonomous (`leave_parkingzone`, `intaketest`) and the `GyroAuto` test |
| Pattern | Composition: `new RobotHardware()`, then `robot.init(hardwareMap)` | Inheritance: abstract `LinearOpMode` subclass; call `initAll()` |
| Drive motor fields | `motorfl`, `motorfr`, `motorbl`, `motorbr` | `frontleftDrive`, `frontrightDrive`, `backleftDrive`, `backrightDrive` |
| IMU mounting | logo `UP`, USB `FORWARD` | logo `LEFT`, USB `UP` |
| Hogback PIDF | set explicitly | SDK defaults |
| Pedal servo | mapped | not mapped |

Drive and hogback motor directions are shared: both layers read them from `BotCoefficients`, so change them only there. Positive drive power or encoder target means forward in both TeleOp and autonomous; don't compensate for a wrong direction by flipping signs in an OpMode.

An earlier attempt to merge the two was reverted (4ce2440).

Device names in the Control Hub configuration: `motorfl`, `motorfr`, `motorbl`, `motorbr`, `hogback`, `intake1`, `intake2` (motors), `gate`, `pedal` (servos), `imu`.

`AutoHardware` provides the autonomous movement helpers: `encoderDrive` (inches), `driveMotors` (raw encoder ticks, optional yaw hold), and `turnToTargetYaw`.

### TeleOp

`OpMode4` is the current TeleOp; `OpMode3` is superseded (per commit 2383008) and has different drive mixing and gate values. In `OpMode4`, gamepad1 drives the mecanum base and gamepad2 runs the hogback, intake, gate and pedal.

### Launcher

The hogback is the launcher motor; the gate releases game pieces to it. `OpMode4.launch()` is a state machine (`IDLE` -> `CLOSED` -> `OPEN`) that opens the gate only while the hogback is at speed.

- **Launch velocities are negative.** "At speed" means `getVelocity() <= HOGBACK_MIN_VELOCITY`. `OpMode3` still has these comparisons the wrong way round.
- `launch()` runs every loop and writes both the hogback and the gate, so it overrides hogback writes made earlier in the loop. The manual d-pad gate override is deliberately placed after it.

### Constants

`BotCoefficients` holds the shared powers, velocities and pedal positions, but some values are duplicated: `GATE_OPEN`/`GATE_CLOSED` are defined in each OpMode (and 0.45 is hardcoded in `RobotHardware.init`), and `intaketest` redeclares its own copies of the hogback and intake constants. Check for these copies when tuning.

## Branches

`origin` is the team's repo and `upstream` is the FTC SDK. Work is organized in per-competition branches (`Meet-0`, `meet-1`, `Meet-2`), plus `test-rig*` and personal branches.
