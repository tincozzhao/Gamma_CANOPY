package org.firstinspires.ftc.teamcode.pedro;

import com.pedropathing.algorithm.Foresight;
import com.pedropathing.algorithm.ForesightConfig;
import com.pedropathing.controllers.Controller;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Matrix;
import com.pedropathing.math.Vector2D;
import com.pedropathing.revhub.drivetrains.Mecanum;
import com.pedropathing.revhub.drivetrains.MecanumConfig;
import com.pedropathing.revhub.localizers.PinpointConfig;
import com.pedropathing.revhub.localizers.PinpointLocalizer;
import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;

public class Constants {
    public static MecanumConfig drivetrainConfig = new MecanumConfig(c -> {
        c.frontLeftName.set("motorfl");
        c.frontRightName.set("motorfr");
        c.backLeftName.set("motorbl");
        c.backRightName.set("motorbr");
        c.frontLeftDirection.set(DcMotorSimple.Direction.REVERSE);
        c.frontRightDirection.set(DcMotorSimple.Direction.FORWARD);
        c.backLeftDirection.set(DcMotorSimple.Direction.REVERSE);
        c.backRightDirection.set(DcMotorSimple.Direction.FORWARD);
    });
    public static PinpointConfig localizerConfig = new PinpointConfig(c -> {
        c.name.set("pinpoint");
        c.podType.set(GoBildaPinpointDriver.GoBildaOdometryPods.goBILDA_4_BAR_POD);
        c.xPodOffset.set(-3.0254036610520734);
        c.yPodOffset.set(-6.153976560577633);
        c.xPodDirection.set(GoBildaPinpointDriver.EncoderDirection.REVERSED);
        c.yPodDirection.set(GoBildaPinpointDriver.EncoderDirection.REVERSED);
        c.globalDistanceUnit.set(DistanceUnit.INCH);
        c.offsetUnits.set(DistanceUnit.INCH);
    });

    public static ForesightConfig foresightConfig = new ForesightConfig(
            c -> {
                Controller primaryTranslationalForward = Controller.proportional(0.24657515503755675);
                Controller secondaryTranslationalForward = Controller.proportional(0.09110293117689047);
                Controller primaryTranslationalLateral = Controller.proportional(0.3872500831569466);
                Controller secondaryTranslationalLateral = Controller.proportional(0.14307855821369697);

                c.forwardTranslational.set(Controller.piecewise(secondaryTranslationalForward).put(2.5, primaryTranslationalForward));
                c.strafeTranslational.set(Controller.piecewise(secondaryTranslationalLateral).put(2.5, primaryTranslationalLateral));

                c.coast.set(Controller.proportionalFeedforward(0.017324243841646162));
                c.brake.set(Controller.proportionalFeedforward(0.014725607265399237));

                c.headingFeedback.set(Controller.proportional(4.367656862906801));
                c.headingBrakeCoefficients.set(Vector2D.cartesian(0.04180931206007027, 0.00931152367260241));

                c.linearBrakeCoefficients.set(Matrix.diag(0.053688994792122406, 0.05186456873799228));
                c.quadraticBrakeCoefficients.set(Matrix.diag(0.002557324824064782, 0.0026074255065511634));

                c.maxAchievableForwardVelocity.set(57.34537301227042);
                c.maxAchievableStrafeVelocity.set(44.528755249519826);
                c.naturalForwardDeceleration.set(29.474282484201236);
                c.naturalStrafeDeceleration.set(66.22211621883287);
            }
    );
    public static Follower create(HardwareMap h) {
        return new Follower(
                new PinpointLocalizer(h, localizerConfig),
                new Mecanum(h, drivetrainConfig),
                new Foresight(foresightConfig)
        );
    }
}