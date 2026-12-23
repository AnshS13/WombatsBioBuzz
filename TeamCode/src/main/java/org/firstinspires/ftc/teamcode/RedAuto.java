package org.firstinspires.ftc.teamcode;

import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;
import com.qualcomm.robotcore.util.Range;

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
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

import org.firstinspires.ftc.teamcode.pedro.Constants;
//This is a test comment in the local file
//Now I am dangerously changing in the remote.

@Autonomous(name = "Red Auton Code", group = "Autonomous")
public class RedAuto extends LinearOpMode
{
    DcMotor frontLeft;

    DcMotor frontRight;
    DcMotor backLeft;
    DcMotor backRight;
    Limelight3A limelight;

    //ColorSensor colorSensor;

    DcMotor intake;
    DcMotorEx flywheel;
    DcMotor transfer;
    DcMotor turretMotor;

    String color = "";

    double ShootingVelocity = 1260;

    double highVelo = 1250;
    double lowVelo = 1000;

    double currentTarget = highVelo;
    double[] stepSizes = {10.0, 1.0, 0.1, 0.001, 0.0001};

    int stepIndex = 1;

    double motorSpeed = 1;
    double shooterP = 47.32232;
    //109.772
    double shooterF = 16.07483334;
    boolean autoAim = false;
    double speedModifier = 0.05    ;
    double degreeOfError = 5.0;
    double filteredTX = 0;
    double smoothingFactor = 0.2;

    final double cameraAngle = Math.PI/6;
    final double hiveHeight = 155; //in centimeters
    double minTurretPower = 0.2;
    double maxTurretPower = 0.7;

    double previousTurretPower = 0;
    double maxPowerChange = 0.025;

    private Follower follower;

    private final PoseFactory poseFactory = PoseFactory.degrees();

    private final Pose start = poseFactory.of(55.8769, 9.1014, 90);
    private final Pose path1 = poseFactory.of(13.1674, 95.941, 90);

    public Command autoRoutine()
    {
        return sequential(
                shootFour(2000),
                follow(follower, path1().with(Constants.foresightConfig.maxPathSpeed.at(0.5)))
        );
    }


    @Override
    public void runOpMode()
    {
        frontLeft = hardwareMap.get(DcMotor.class, "frontLeft");
        frontRight = hardwareMap.get(DcMotor.class, "frontRight");
        frontRight.setDirection(DcMotorSimple.Direction.REVERSE);
        backLeft = hardwareMap.get(DcMotor.class, "backLeft");
        backRight = hardwareMap.get(DcMotor.class, "backRight");
        backRight.setDirection(DcMotorSimple.Direction.REVERSE);
        //colorSensor = hardwareMap.get(ColorSensor.class, "color");

        intake = hardwareMap.get(DcMotor.class, "intake");
        flywheel = hardwareMap.get(DcMotorEx.class, "flywheel");
        flywheel.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        turretMotor = hardwareMap.get(DcMotor.class, "turretMotor");
        transfer = hardwareMap.get(DcMotor.class, "transfer");
        limelight = hardwareMap.get(Limelight3A.class, "limelight");
        limelight.pipelineSwitch(0);
        limelight.start();

        PIDFCoefficients pidfCoefficients = new PIDFCoefficients(shooterP, 0, 0, shooterF);
        flywheel.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, pidfCoefficients);

        Scheduler.reset();
        follower = org.firstinspires.ftc.teamcode.pedro.Constants.create(hardwareMap);
        follower.setPose(start);
        follower.update();
        waitForStart();
        schedule(autoRoutine());
        telemetry.addData("Telemetry", "Called");

        if(opModeIsActive())
        {
            follower.update();
            Scheduler.execute();

            telemetry.addData("x", follower.pose().x());
            telemetry.addData("y", follower.pose().y());
            telemetry.addData("heading", follower.pose().heading());

            if (follower.currentPath() != null)
            {
                telemetry.addData("Current path distance remaining", follower.distanceToEndpoint());
                telemetry.addData("Path number", follower.pathIndex());
            }

            telemetry.update();
        }
    }

    public Path path1()
    {
        return Paths.line(start, path1).linear(start, path1);
    }
    public void setMotorsPower(double fLSpeed,double fRSpeed,double rLSpeed,double rRSpeed)//function to set all motors to the same speed
    {
        //set the powers to drive the robot
        frontLeft.setPower(fLSpeed);
        frontRight.setPower(fRSpeed);
        backLeft.setPower(rLSpeed);
        backRight.setPower(rRSpeed);
    }



    public void turnLeft(int time)
    {
        setMotorsPower(0,0.5,0.5,0);
        sleep(time);
        setMotorsPower(0,0,0,0);
    }
    public void moveForward(int time)
    {
        setMotorsPower(0.5,0.5,0.5,0.5);
        sleep(time);
        setMotorsPower(0,0,0,0);
    }

    public Command shootFour(int time)
    {
        return sequential(
                instant(() -> flywheel.setVelocity(ShootingVelocity)),
                waitMs(2000),                       // spin up
                instant(() ->
                {
                    intake.setPower(1);
                    transfer.setPower(-1);
                }),
                waitMs(time),                       // feed
                instant(() ->
                {
                    intake.setPower(0);
                    transfer.setPower(0);
                    flywheel.setVelocity(0);
                })
        );
    }
    public double getDistanceMeters(double offset)/*Offset should be in Degrees*/
    {
        return hiveHeight/Math.sin(cameraAngle+(offset*(Math.PI/180)));

//        return 0.0;
    }

}



