# Pedro Pathing on test-rig-tinco

Pedro Pathing 3.0.2 and AutoTune 1.0.3 are installed in TeamCode. Existing OpModes
remain available. Select the new Pedro modes to use this integration.

## Hardware configuration

Keep these exact names in the active Robot Controller configuration. This code
uses the current configuration's names; it does not change hub ports or upload a
new configuration to the robot.

| Device | Hardware name | Setup |
| --- | --- | --- |
| Front left drive | motorfl | REVERSE, encoder, RUN_WITHOUT_ENCODER |
| Front right drive | motorfr | FORWARD, encoder, RUN_WITHOUT_ENCODER |
| Back left drive | motorbl | REVERSE, encoder, RUN_WITHOUT_ENCODER |
| Back right drive | motorbr | FORWARD, encoder, RUN_WITHOUT_ENCODER |
| Hogback shooter | hogback | FORWARD, RUN_USING_ENCODER, PIDF 10/3/0/12 |
| First intake | intake1 | FORWARD, RUN_WITHOUT_ENCODER, BRAKE |
| Second intake | intake2 | FORWARD, RUN_WITHOUT_ENCODER, BRAKE |
| Gate servo | gate | Closed 0.45; open 1.0; standard servo direction/range |
| Hub IMU | imu | Logo UP; USB FORWARD |

All drive motors must support DcMotorEx, as normal REV Hub motors do, and all four
motor encoder cables must be connected. No odometry pods, Pinpoint, OTOS, webcam,
or Limelight are required. Motor directions and hub orientation come from the
branch's RobotHardware configuration and must be checked against the physical rig.

Pedro controls the drivetrain. Servos, intake motors, and shooter continue to use
the FTC SDK through PedroRobot, which reuses RobotHardware and BotCoefficients.
The existing shooter settings are preserved: -1050 ticks/sec target, -950 ticks/sec
ready threshold, +0.8 reverse power. Intake in/reverse powers are +0.4/-0.4.
No mechanism is automatically activated by the sample path.

## What is ready

- `Pedro Test Rig` (TeleOp): Pedro mecanum drive plus all existing mechanisms.
- `Pedro Localization Test` (TeleOp): motors stay unpowered while you push/rotate
  the robot and inspect encoder/IMU localization.
- `Test Rig Foresight` in Pedro AutoTune: official Quickstart procedure wired to
  this rig's drive and localizer. Local adaptation adds STOP checks, deadlines,
  and immediate motor cleanup on exit.
- `BIOBUZZ Red Leave + Park` and `BIOBUZZ Blue Leave + Park` (Autonomous):
  three-segment leave/park routes based on your field sketch. See
  `BIOBUZZ_LEAVE_PARK.md` for starting alignment, scoring intent, and footprint settings.
- `BIOBUZZ Red Shoot Two + Park` and `BIOBUZZ Blue Shoot Two + Park` (Autonomous):
  drive to the shooting pose, execute two timed feed pulses, then return and park.
  See `BIOBUZZ_SHOOT_PARK.md` for feed timing, aiming, and your revised blue return.
- `Pedro 12 Inch Path Test` (Autonomous): a straight 12-inch path, blocked until
  localization is calibrated and actual Foresight tuning values are configured.

These are software-installed and build-tested; physical operation is not yet
verified. The existing encoder-based autonomous routines are not rewritten.

## First use and calibration

1. Sync Gradle, build, and install TeamCode onto the robot controller normally.
2. Use `Pedro Test Rig` to verify individual hardware behavior. Drive is limited to
   35% stick power. GP1 right stick moves, left stick X turns. Forward stick moves
   forward, left stick movement strafes left, and left turn input rotates CCW.
   This is conventional robot-centric control; the old OpMode3 stick signs are not
   copied. GP1 Y resets the reported pose.
3. GP2 A runs both intakes inward; X reverses them; B stops them (latched controls).
   GP2 right stick up spins the shooter and opens the gate once velocity is ready;
   down reverses the shooter; neutral stops it and closes the gate. D-pad right
   manually opens the gate; left closes it, overriding the automatic decision.
   STOP zeros motors and closes the gate.
4. Run `Pedro Localization Test`. At zero heading, push straight forward a measured
   24 inches: X should increase and Y should stay near zero. Reset with GP1 A and
   push left 24 inches: Y should increase. Rotate CCW: heading should increase.
   Calibration formula for either axis:

   `newTicksPerInch = oldTicksPerInch * reportedDistance / measuredDistance`

   Put the positive results into `FORWARD_TICKS_PER_INCH` and
   `STRAFE_TICKS_PER_INCH` in `pedro/Constants.java`. The initial 31.3 forward value
   is inherited from AutoHardware; 31.3 lateral is only an initial estimate.
   If a reported axis has the wrong sign, correct directions/wiring before scaling.
   Verify again, then set `LOCALIZATION_CALIBRATED = true`.
5. Rebuild/deploy. While connected to the robot network, open Pedro AutoTune at
   `http://192.168.43.1:10158` for a Control Hub (use the actual controller IP on
   other networks). Select `Test Rig Foresight` and complete its prompted tests.
   These tests move the robot; use the clearance requested by each tuning step.
6. Copy its generated `ForesightConfig` declaration over the empty
   `foresightConfig` declaration in `pedro/Constants.java`. Its Controller, Matrix,
   and Vector2D imports are already present. Do not use coefficients from 5218 or
   another robot. Rebuild/deploy, then run the 12-inch path test.

`PATH_SPEED_LIMIT` caps the test follower's path speed fraction at 0.35. Keep
`robot.update()` running continuously during paths and mechanism waits. End every
Pedro OpMode with `robot.stop()` in a finally block, as the examples do.

Drive-wheel localization accumulates error from mecanum slip and cannot observe
external motion that does not turn the wheels. Dedicated odometry is an optional
future improvement; this installation uses the hardware you confirmed is present.

## Files

- `common/hardware/HardwareNames.java`: shared hardware-map names.
- `common/hardware/BotCoefficients.java`: existing mechanism settings and gate positions.
- `pedro/Constants.java`: drive directions, IMU mounting, calibration, follower factory.
- `pedro/DriveEncoderImuLocalizer.java`: four wheel encoders plus IMU pose tracking.
- `pedro/PedroRobot.java`: common drivetrain/mechanism access for new autos.
- `pedro/opmode/`: the Pedro hardware tests and autonomous modes.
- `pedro/Tuning.java`: AutoTune registration.

Use `Constants.create(hardwareMap)` for a drive-only follower after tuning, or
`new PedroRobot(hardwareMap)` plus `enableAutonomous()` when using the mechanisms.
Call `robot.spinShooter()`, `shooterReady()`, `openGate()`, `closeGate()`,
`intakeIn()`, `intakeReverse()`, and `intakeStop()` from your own autonomous states.

## Sources

- Official installation: https://pedropathing.com/docs/pathing/installation
- Official constants/tuning: https://pedropathing.com/docs/pathing/tuning/constants
- Pedro release: https://github.com/Pedro-Pathing/PedroPathing/releases/tag/v3.0.2
- AutoTune: https://github.com/Pedro-Pathing/AutoTune/tree/v1.0.3
- Imported Foresight procedure: Quickstart commit
  `4f33ef5bbbd99ebfe978f0b86046ca43469e2df2`, with upstream license retained next to it.
