package org.firstinspires.ftc.teamcode.opmode.OpMode;

import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import org.firstinspires.ftc.teamcode.common.hardware.RobotHardware;

@TeleOp(name = "CatapultTest", group = "Test")
public class CatapultTest extends RobotHardware {

    @Override
    public void runOpMode() throws InterruptedException {

        // Initialize robot hardware
        initAll();

        telemetry.addData("Status", "Initialization complete");
        telemetry.addData("Left Motor Found", catapultLeft != null);
        telemetry.addData("Right Motor Found", catapultRight != null);
        telemetry.update();

        waitForStart();

        while (opModeIsActive()) {

            telemetry.addData("Left Motor",
                    catapultLeft != null ? "Connected" : "NOT FOUND");

            telemetry.addData("Right Motor",
                    catapultRight != null ? "Connected" : "NOT FOUND");

            telemetry.addData("Status", "Hardware check only");
            telemetry.update();

            idle();
        }
    }
}