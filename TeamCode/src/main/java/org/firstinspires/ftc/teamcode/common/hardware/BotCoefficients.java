package org.firstinspires.ftc.teamcode.common.hardware;

import com.qualcomm.robotcore.hardware.DcMotorSimple.Direction;

public class BotCoefficients {

    // Motor directions, shared by RobotHardware (TeleOp) and AutoHardware (autonomous).
    // Positive drive power / encoder target = that wheel drives the robot FORWARD.
    public static final Direction MOTOR_FL_DIRECTION = Direction.REVERSE;
    public static final Direction MOTOR_FR_DIRECTION = Direction.FORWARD;
    public static final Direction MOTOR_BL_DIRECTION = Direction.REVERSE;
    public static final Direction MOTOR_BR_DIRECTION = Direction.FORWARD;
    public static final Direction HOGBACK_DIRECTION = Direction.REVERSE;
}
