package org.firstinspires.ftc.teamcode.opmode.OpMode;

import static org.firstinspires.ftc.teamcode.common.hardware.BotCoefficients.HOGBACK_MIN_VELOCITY;
import static org.firstinspires.ftc.teamcode.common.hardware.BotCoefficients.HOGBACK_TARGET_VELOCITY;
import static org.firstinspires.ftc.teamcode.common.hardware.BotCoefficients.PEDAL_DOWN;
import static org.firstinspires.ftc.teamcode.common.hardware.BotCoefficients.PEDAL_UP;
import static org.firstinspires.ftc.teamcode.common.hardware.RobotHardware.LaunchState.IDLE;

import android.annotation.SuppressLint;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.common.hardware.BotCoefficients;
import org.firstinspires.ftc.teamcode.common.hardware.RobotHardware;

//a
@TeleOp(name = "OpMode4")

public class OpMode4 extends LinearOpMode {
    public ElapsedTime mRunTime = new ElapsedTime();

    RobotHardware robot = new RobotHardware();

    private final int sleepMs1 = 0;
    private final boolean bMoveUpHogback = false;
    private final boolean wasPusherMoving = false;
    RobotHardware.LaunchState launchState = null;

    public static final double GATE_OPEN = 1.0;
    public static final double GATE_CLOSED = 0.45; // Fully closed position

    /**
     * This function is executed when this Op Mode is selected from the Driver Station.
     */
    @SuppressLint("DefaultLocale")
    @Override
    public void runOpMode() throws InterruptedException {

        robot.init(hardwareMap);
        telemetry.addData("Status", "Initialized");
        telemetry.setMsTransmissionInterval(11);


        // Put initialization blocks here.

        waitForStart();
        while (opModeIsActive()) {
            double horizontal = gamepad1.right_stick_x;
            double vertical = -1.0 * gamepad1.right_stick_y; // stick up is negative
            double turn = gamepad1.left_stick_x;

            double flPower = vertical + turn + horizontal;
            double frPower = vertical - turn - horizontal;
            double blPower = vertical + turn - horizontal;
            double brPower = vertical - turn + horizontal;
            double scaling = Math.max(1.0,
                    Math.max(Math.max(Math.abs(flPower), Math.abs(frPower)),
                            Math.max(Math.abs(blPower), Math.abs(brPower))));
            flPower = flPower / scaling;
            frPower = frPower / scaling;
            blPower = blPower / scaling;
            brPower = brPower / scaling;
            robot.setDrivePower(flPower, frPower, blPower, brPower);

            telemetry.addLine(String.format("FL: %d \nBL %d \nFR: %d \nBR: %d ",
                    robot.motorfl.getCurrentPosition(),
                    robot.motorbl.getCurrentPosition(),
                    robot.motorfr.getCurrentPosition(),
                    robot.motorbr.getCurrentPosition()
            ));

            telemetry.addData("Launch State", launchState);
            telemetry.update();
        }
    }

    public void launch(boolean shotRequested) {
        if (launchState == null) {
            launchState = IDLE;
        }
    }
}




