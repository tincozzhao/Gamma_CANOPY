
package org.firstinspires.ftc.teamcode.auto;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

@Autonomous(name = "AutoShoot", group = "Robot")

public class AutoShoot extends AutoHardware {

    // Hogback velocity
    private static final double HOGBACK_TARGET_VELOCITY = 1300;
    private static final double HOGBACK_MIN_VELOCITY = 1200;

    // Intake power
    private static final double INTAKE_POWER = 0.8;

    // Gate positions
    private static final double GATE_OPEN = 1.0;
    private static final double GATE_CLOSED = 0.0;

    // Shooting duration
    private static final double SHOOT_TIME = 10.0;

    @Override
    public void runOpMode() {

        // Initialize hardware
        initAll();

        // Close gate before starting
        gate.setPosition(GATE_CLOSED);

        telemetry.addLine("AutoShoot Ready");
        telemetry.update();

        waitForStart();

        if (isStopRequested()) return;

        // 1. Move forward 2 inches
        telemetry.addLine("Moving Forward...");
        telemetry.update();

        encoderDrive(1.0, 8.0, 8.0, 3.0);
        if (!opModeIsActive()) return;

        // 2. Start hogback
        hogback.setVelocity(HOGBACK_TARGET_VELOCITY);

        // 3. Start intake
        intake1.setPower(INTAKE_POWER);
        intake2.setPower(INTAKE_POWER);

        // 4. Wait for minimum hogback velocity
        while (opModeIsActive() &&
                hogback.getVelocity() < HOGBACK_MIN_VELOCITY) {

            telemetry.addData("Hogback Velocity",
                    hogback.getVelocity());

            telemetry.addData("Target Velocity",
                    HOGBACK_TARGET_VELOCITY);

            telemetry.addData("Minimum Velocity",
                    HOGBACK_MIN_VELOCITY);

            telemetry.addLine("Waiting for shooting velocity...");
            telemetry.update();

            idle();
        }

        if (!opModeIsActive()) return;

        // 5. Open gate
        gate.setPosition(GATE_OPEN);

        // 6. Shoot for 10 seconds
        runtime.reset();

        while (opModeIsActive() &&
                runtime.seconds() < SHOOT_TIME) {

            telemetry.addData("Hogback Velocity",
                    hogback.getVelocity());

            telemetry.addData("Shooting Time",
                    "%.1f sec", runtime.seconds());

            telemetry.addLine("SHOOTING");
            telemetry.update();

            idle();
        }

        // 7. Stop all mechanisms
        hogback.setVelocity(0);

        intake1.setPower(0);
        intake2.setPower(0);

        gate.setPosition(GATE_CLOSED);

        telemetry.addLine("AutoShoot Complete");
        telemetry.update();
    }
}
