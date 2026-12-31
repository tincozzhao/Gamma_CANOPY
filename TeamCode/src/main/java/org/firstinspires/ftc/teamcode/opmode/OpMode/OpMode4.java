package org.firstinspires.ftc.teamcode.opmode.OpMode;

import static org.firstinspires.ftc.teamcode.common.hardware.BotCoefficients.HOGBACK_MIN_VELOCITY;
import static org.firstinspires.ftc.teamcode.common.hardware.BotCoefficients.HOGBACK_TARGET_VELOCITY;
import static org.firstinspires.ftc.teamcode.common.hardware.BotCoefficients.PEDAL_DOWN;
import static org.firstinspires.ftc.teamcode.common.hardware.BotCoefficients.PEDAL_UP;
import static org.firstinspires.ftc.teamcode.common.hardware.RobotHardware.LaunchState.IDLE;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.common.hardware.BotCoefficients;
import org.firstinspires.ftc.teamcode.common.hardware.RobotHardware;

@TeleOp(name = "OpMode4")
public class OpMode4 extends LinearOpMode {

    RobotHardware robot = new RobotHardware();

    private RobotHardware.LaunchState launchState = null;

    public static final double GATE_OPEN = 1.0;
    public static final double GATE_CLOSED = 0.45;

    // Gate delay timer
    // Gate delay timer
    private ElapsedTime gateTimer = new ElapsedTime();
    private boolean gateWaiting = false;

    private static final double GATE_DELAY = 1.5;

    // Pause between shots
    private ElapsedTime shotPauseTimer = new ElapsedTime();
    private boolean shotPauseActive = false;

    private static final double SHOT_PAUSE = 1.0;


    @Override
    public void runOpMode() throws InterruptedException {

        robot.init(hardwareMap);

        telemetry.addData("Status", "Initialized");
        telemetry.update();

        waitForStart();

        while (opModeIsActive()) {

            // --------------------------------
            // DRIVETRAIN
            // --------------------------------

            double horizontal = -gamepad1.right_stick_x;
            double vertical = gamepad1.right_stick_y;
            double turn = -gamepad1.left_stick_x;

            double flPower = vertical + turn + horizontal;
            double frPower = vertical - turn - horizontal;
            double blPower = vertical + turn - horizontal;
            double brPower = vertical - turn + horizontal;

            double scaling = Math.max(
                    1.0,
                    Math.max(
                            Math.max(Math.abs(flPower), Math.abs(frPower)),
                            Math.max(Math.abs(blPower), Math.abs(brPower))
                    )
            );

            flPower /= scaling;
            frPower /= scaling;
            blPower /= scaling;
            brPower /= scaling;

            robot.setDrivePower(flPower, frPower, blPower, brPower);

            telemetry.addLine(String.format(
                    "FL: %d\nBL: %d\nFR: %d\nBR: %d",
                    robot.motorfl.getCurrentPosition(),
                    robot.motorbl.getCurrentPosition(),
                    robot.motorfr.getCurrentPosition(),
                    robot.motorbr.getCurrentPosition()
            ));

            // --------------------------------
            // HOGBACK CONTROL
            // --------------------------------

            if (gamepad2.right_stick_y > 0.5) {

                // Manual reverse
                robot.gate.setPosition(GATE_CLOSED);
                robot.hogback.setPower(BotCoefficients.HOGBACK_POWERDOWN);
                launchState = IDLE;
                gateWaiting = false;

            } else {

                // Automatic shooting control
                launch(gamepad2.right_stick_y < -0.5);
            }

            // --------------------------------
            // INTAKE
            // --------------------------------

            if (gamepad2.a) {

                robot.intake1.setPower(BotCoefficients.INTAKE_POWER);
                robot.intake2.setPower(BotCoefficients.INTAKE_POWER);

            } else if (gamepad2.x) {

                robot.intake1.setPower(BotCoefficients.INTAKE_REVERSE);
                robot.intake2.setPower(BotCoefficients.INTAKE_REVERSE);

            } else if (gamepad2.b) {

                robot.intake1.setPower(BotCoefficients.INTAKE_STOP);
                robot.intake2.setPower(BotCoefficients.INTAKE_STOP);
            }

            // --------------------------------
            // MANUAL GATE CONTROL
            // --------------------------------

            if (gamepad2.dpad_right) {
                robot.gate.setPosition(GATE_OPEN);

            } else if (gamepad2.dpad_left) {
                robot.gate.setPosition(GATE_CLOSED);
            }

            // --------------------------------
            // PEDAL CONTROL
            // --------------------------------

            if (gamepad2.dpad_up) {
                robot.pedal.setPosition(PEDAL_UP);

            } else if (gamepad2.dpad_down) {
                robot.pedal.setPosition(PEDAL_DOWN);
            }

            // --------------------------------
            // TELEMETRY
            // --------------------------------

            telemetry.addData(
                    "Hogback Velocity",
                    robot.hogback.getVelocity()
            );

            telemetry.addData(
                    "Target Velocity",
                    HOGBACK_TARGET_VELOCITY
            );

            telemetry.addData(
                    "Minimum Velocity",
                    HOGBACK_MIN_VELOCITY
            );

            telemetry.addData(
                    "Launch State",
                    launchState
            );

            telemetry.addData(
                    "Gate Position",
                    robot.gate.getPosition()
            );

            telemetry.addData(
                    "Gate Timer",
                    gateWaiting ? gateTimer.seconds() : "Not waiting"
            );

            telemetry.update();
        }
    }

    // --------------------------------
    // SHOOTING STATE MACHINE
    // --------------------------------

    public void launch(boolean shotRequested) {

        if (launchState == null) {
            launchState = IDLE;
        }

        switch (launchState) {

            case IDLE:

                robot.gate.setPosition(GATE_CLOSED);
                robot.hogback.setPower(BotCoefficients.HOGBACK_STOP);

                gateWaiting = false;

                if (shotRequested) {
                    launchState = RobotHardware.LaunchState.CLOSED;
                }

                break;

            case CLOSED:

                if (!shotRequested) {

                    robot.gate.setPosition(GATE_CLOSED);
                    robot.hogback.setPower(BotCoefficients.HOGBACK_STOP);

                    gateWaiting = false;
                    launchState = IDLE;
                    break;
                }

                robot.gate.setPosition(GATE_CLOSED);

                robot.hogback.setVelocity(HOGBACK_TARGET_VELOCITY);

                // Check whether hogback has reached minimum speed
                double currentSpeed = Math.abs(robot.hogback.getVelocity());
                double minimumSpeed = Math.abs(HOGBACK_MIN_VELOCITY);

                if (currentSpeed >= minimumSpeed) {

                    // Start timer once minimum speed is reached
                    if (!gateWaiting) {
                        gateTimer.reset();
                        gateWaiting = true;
                    }

                    // Open gate after 1.5 seconds
                    if (gateTimer.seconds() >= GATE_DELAY) {

                        robot.gate.setPosition(GATE_OPEN);

                        launchState = RobotHardware.LaunchState.OPEN;
                        gateWaiting = false;
                    }

                } else {

                    // Reset timer if hogback drops below minimum speed
                    gateWaiting = false;
                }

                break;

            case OPEN:

                if (!shotRequested) {

                    robot.gate.setPosition(GATE_CLOSED);
                    robot.hogback.setPower(BotCoefficients.HOGBACK_STOP);

                    gateWaiting = false;
                    launchState = IDLE;
                    break;
                }

                robot.hogback.setVelocity(HOGBACK_TARGET_VELOCITY);

                // Close gate if hogback loses too much velocity
                double openSpeed = Math.abs(robot.hogback.getVelocity());

                if (gamepad2.dpad_left || openSpeed < Math.abs(HOGBACK_MIN_VELOCITY)) {

                    robot.gate.setPosition(GATE_CLOSED);

                    gateWaiting = false;
                    launchState = RobotHardware.LaunchState.CLOSED;

                } else {

                    robot.gate.setPosition(GATE_OPEN);
                }

                break;
        }
    }
}