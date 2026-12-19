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

    public static final double HOGBACK_POWERUP = -0.8;
    public static final double HOGBACK_POWERDOWN = 0.8;
    public static final double HOGBACK_STOP = 0.0;

    public static final double PEDAL_UP = 0.0;
    public static final double PEDAL_DOWN = 0.6;                                                                                                                                                 ;


    public static final double INTAKE_POWER = 0.4;
    public static final double INTAKE_REVERSE = -0.4;

    public static final double INTAKE_STOP = 0.0;

    public static final double HOGBACK_TARGET_VELOCITY = -1050;
    public static final double HOGBACK_MIN_VELOCITY = -950;

    public static final double AUTO_TARGET_VELOCITY = -1200;

    public static final double AUTO_MIN_VELOCITY = -1100;


}
