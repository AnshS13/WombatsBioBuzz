package org.firstinspires.ftc.teamcode;

import static com.pedropathing.api.Paths.*;
        import com.pedropathing.api.Paths;

import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;
import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.commands.Commands.*;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;

import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.Servo;

@Autonomous(name = "AutoBluePath", group = "Autonomous")
public class BlueAuto extends LinearOpMode {
    Limelight3A limelight;
    boolean autoAim = false;
    double speedModifier = 0.05    ;
    double degreeOfError = 5.0;
    double filteredTX = 0;
    double smoothingFactor = 0.2;

    final double cameraAngle = Math.PI/6;
    final double hiveHeight = 155; //in centimeters
    double minTurretPower = 0.05;
    double maxTurretPower = 0.4;

    double previousTurretPower = 0;

    DcMotor intake;

    DcMotor transfer;

    //DcMotorEx shooter;
    Servo flowerRamp;
    String color = "";

    double shooterP = 47.32232;
    //109.772
    double shooterF = 16.07483334;
    int ShootingVelocity = 1250;

    double highVelo = 1250;
    int lowVelo = 1000;

    double currentTarget = highVelo;
    DcMotor turretMotor;
    DcMotorEx flywheel;


    private Follower follower;

    private final PoseFactory poseFactory = PoseFactory.degrees();

    private final Pose start = poseFactory.of(79.8217, 132.348, 270);
    private final Pose path1 = poseFactory.of(125.4746, 94.3979, 0);
    private final Pose path1Control1 = poseFactory.of(83.4254, 103.7753, 0);
    private final Pose point2Start = poseFactory.of(125.4746, 94.3979, 0);
    private final Pose point2 = poseFactory.of(76.4762, 9.4427, 90);
    private final Pose point2Control1 = poseFactory.of(92.9992, 97.5306, 0);
    private final Pose point2Control2 = poseFactory.of(141.5, 0.468, 0);
    private final Pose point2Control3 = poseFactory.of(80.0144, 40.2392, 0);
    private final Pose point3Start = poseFactory.of(76.4762, 9.4427, 90);
    private final Pose point3 = poseFactory.of(95.0619, 25.335, 270);
    private final Pose point3Control1 = poseFactory.of(79.9359, 40.1571, 0);
    private final Pose point4Start = poseFactory.of(95.0619, 25.335, 270);
    private final Pose point4 = poseFactory.of(94.6638, 13.5046, 270);
    private final Pose point5Start = poseFactory.of(94.6638, 13.5046, 270);
    private final Pose point5 = poseFactory.of(73.0081, 9.3722, 90);
    private final Pose point5Control1 = poseFactory.of(84.7613, 62.3298, 0);
    private final Pose point6Start = poseFactory.of(73.0081, 9.3722, 90);
    private final Pose point6 = poseFactory.of(125.33, 46.7941, 90);
    private final Pose point6Control1 = poseFactory.of(75.9731, 26.4406, 0);


    // Autonomous routine

    /// //////
    /// flywheel.setVelocity(ShootingVelocity),
    ///                 waitMs(500),
    ///                 transfer.setPower(-1),
    ///                 intake.setPower(-1),
    ///                 waitMs(3500),
    ///                 flywheel.setVelocity(0),
    ///                 transfer.setPower(0),
    ///                 intake.setPower(0),
    /// //////
    /// transfer.setPower(-1),
    ///                 intake.setPower(-1),
    ///                 waitMs(2000),
    ///                 transfer.setPower(0),
    ///                 intake.setPower(0),
    /// //////
    public Command autoRoutine() {
        return sequential(
                //Path 1
                instant(() -> flywheel.setVelocity(ShootingVelocity)),
                waitMs(500),
                instant(() -> {
                    transfer.setPower(-1);
                    intake.setPower(-1);
                }),
                waitMs(3500),
                instant(() -> {
                            flywheel.setVelocity(0);
                            transfer.setPower(0);
                            intake.setPower(0);
                        }),
                follow(follower, path1()),

                //Path 2
                instant(() -> {
                    transfer.setPower(-1);
                    intake.setPower(-1);
                }),
                waitMs(2000),
                instant(() -> {
                    transfer.setPower(0);
                    intake.setPower(0);
                }),
                follow(follower, path2()),

                //Path 3
                instant(() -> flywheel.setVelocity(ShootingVelocity)),
                waitMs(500),
                instant(() -> {
                    transfer.setPower(-1);
                    intake.setPower(-1);
                }),
                waitMs(3500),
                instant(() -> {
                    flywheel.setVelocity(0);
                    transfer.setPower(0);
                    intake.setPower(0);
                }),
                follow(follower, path3()),

                //Path 4
                waitMs(100),
                follow(follower, path4()),

                //Path 5
                instant(() -> {
                            transfer.setPower(-1);
                            intake.setPower(-1);
                        }),
                waitMs(2000),
                instant(() -> {
                    transfer.setPower(0);
                    intake.setPower(0);
                }),
                follow(follower, path5()),

                //Path 6
                instant(() -> flywheel.setVelocity(ShootingVelocity)),
                waitMs(500),
                instant(() -> {
                    transfer.setPower(-1);
                    intake.setPower(-1);
                }),
                waitMs(3500),
                instant(() -> {
                    flywheel.setVelocity(0);
                    transfer.setPower(0);
                    intake.setPower(0);
                }),
                follow(follower, path6())
        );
    }

    @Override
    public void runOpMode() {
        flywheel = hardwareMap.get(DcMotorEx.class, "flywheel");
        flywheel.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        Scheduler.reset();
        follower = org.firstinspires.ftc.teamcode.pedro.Constants.create(hardwareMap);
        follower.setPose(start);
        follower.update();

        waitForStart();
        schedule(autoRoutine());

        while (opModeIsActive()) {
            follower.update();
            Scheduler.execute();

            telemetry.addData("x", follower.pose().x());
            telemetry.addData("y", follower.pose().y());
            telemetry.addData("heading", follower.pose().heading());

            if (follower.currentPath() != null) {
                telemetry.addData("Current path distance remaining", follower.distanceToEndpoint());
                telemetry.addData("Path number", follower.pathIndex());
            }

            telemetry.update();
        }
    }

    public Path path1() {
        return Paths.curve(start, path1Control1, path1).linear(start, path1);
    }

    public Path path2() {
        return Paths.curve(point2Start, point2Control1, point2Control2, point2Control3, point2).linear(point2Start, point2);
    }

    public Path path3() {
        return Paths.curve(point3Start, point3Control1, point3).linear(point3Start, point3);
    }

    public Path path4() {
        return Paths.line(point4Start, point4).linear(point4Start, point4);
    }

    public Path path5() {
        return Paths.curve(point5Start, point5Control1, point5).linear(point5Start, point5);
    }

    public Path path6() {
        return Paths.curve(point6Start, point6Control1, point6).linear(point6Start, point6);
    }
}