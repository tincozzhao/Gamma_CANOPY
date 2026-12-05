package org.firstinspires.ftc.teamcode.pedro;

import com.pedropathing.follower.Follower;
import com.pedropathing.localization.Localizer;
import com.pedropathing.paths.Path;
import com.qualcomm.robotcore.hardware.HardwareMap;
import org.firstinspires.ftc.teamcode.common.hardware.BotCoefficients;
import org.firstinspires.ftc.teamcode.common.hardware.RobotHardware;

/**
 * Common access class bridging Pedro Pathing Follower/Localizer with RobotHardware mechanisms.
 */
public class PedroRobot {
    public final RobotHardware hardware;
    public Follower follower;
    public Localizer localizer;

    public PedroRobot(HardwareMap hardwareMap) {
        hardware = new RobotHardware();
        hardware.init(hardwareMap);
    }

    public Follower enableAutonomous() {
        follower = Constants.create(hardware.hwMap);
        if (follower == null) {
            throw new IllegalStateException("Pedro Follower is not configured in Constants.java. Complete tuning first.");
        }
        localizer = follower.localizer;
        return follower;
    }

    public void follow(Path path) {
        if (follower != null) {
            follower.follow(path);
        }
    }

    public void update() {
        if (follower != null) {
            follower.update();
        } else if (localizer != null) {
            localizer.update();
        }
    }

    public void stop() {
        if (follower != null) {
            follower.stop();
        }
        stopShooter();
        intakeStop();
        closeGate();
    }

    public void spinShooter() {
        if (hardware.hogback != null) {
            hardware.hogback.setVelocity(BotCoefficients.AUTO_TARGET_VELOCITY);
        }
    }

    public void stopShooter() {
        if (hardware.hogback != null) {
            hardware.hogback.setPower(0);
        }
    }

    public boolean shooterReady() {
        if (hardware.hogback == null) return false;
        return Math.abs(hardware.hogback.getVelocity()) >= Math.abs(BotCoefficients.AUTO_MIN_VELOCITY);
    }

    public void openGate() {
        if (hardware.gate != null) {
            hardware.gate.setPosition(1.0);
        }
    }

    public void closeGate() {
        if (hardware.gate != null) {
            hardware.gate.setPosition(0.45);
        }
    }

    public void intakeIn() {
        if (hardware.intake1 != null) hardware.intake1.setPower(BotCoefficients.INTAKE_POWER);
        if (hardware.intake2 != null) hardware.intake2.setPower(BotCoefficients.INTAKE_POWER);
    }

    public void intakeReverse() {
        if (hardware.intake1 != null) hardware.intake1.setPower(BotCoefficients.INTAKE_REVERSE);
        if (hardware.intake2 != null) hardware.intake2.setPower(BotCoefficients.INTAKE_REVERSE);
    }

    public void intakeStop() {
        if (hardware.intake1 != null) hardware.intake1.setPower(0);
        if (hardware.intake2 != null) hardware.intake2.setPower(0);
    }
}
