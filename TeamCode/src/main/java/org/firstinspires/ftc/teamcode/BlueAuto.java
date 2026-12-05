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
//This is a test comment in the local file
//Now I am dangerously changing in the remote.

@Autonomous(name = "Blue Auton Code", group = "Autonomous")
public class BlueAuto extends LinearOpMode {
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

    double ShootingVelocity = 1250;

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


    @Override
    public void runOpMode() {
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
        limelight.pipelineSwitch(1);
        limelight.start();

        PIDFCoefficients pidfCoefficients = new PIDFCoefficients(shooterP, 0, 0, shooterF);
        flywheel.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, pidfCoefficients);
        waitForStart();
        telemetry.addData("Telemetry", "Called");

        if (opModeIsActive())
        {

            shootFour(1000);
            //intake.setPower(1267);
            sleep(1000);
            //shooter.setVelocity(0);
            moveForward(6000);

        }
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
        setMotorsPower(0.7,0.7,0.7,0.7);
        sleep(time);
        setMotorsPower(0,0,0,0);
    }

    public void shootFour(int time)
    {
        flywheel.setPower(ShootingVelocity);
        autoAim = true;
        if (autoAim)
        {
            LLResult result = limelight.getLatestResult();

            if (result != null && result.isValid())
            {
                double horizontalOffset = result.getTx();

                telemetry.addData("Auto Aim", "Active");
                telemetry.addData("Distance From Degrees", getDistanceMeters(horizontalOffset));
                telemetry.addData("AprilTag TX", "%.2f", horizontalOffset);

                double targetPower = 0;
                if(getDistanceMeters(horizontalOffset) < 87.5)
                {
                    ShootingVelocity = 1260;
                }
                else
                {
                    ShootingVelocity = 1250;
                }

                if (Math.abs(horizontalOffset) > degreeOfError)
                {
                    targetPower = Range.clip(horizontalOffset * speedModifier, -maxTurretPower, maxTurretPower);

                    // Minimum power to overcome motor friction
                    if (Math.abs(targetPower) < minTurretPower)
                    {
                        targetPower = Math.signum(targetPower) * minTurretPower;
                    }
                }

                // Gradually change motor power
                double powerChange = Range.clip(
                        targetPower - previousTurretPower,
                        -maxPowerChange,
                        maxPowerChange
                );

                previousTurretPower += powerChange;

                turretMotor.setPower(-previousTurretPower);
            }
            else
            {
                turretMotor.setPower(0);
                previousTurretPower = 0;
                telemetry.addData("Auto Aim", "Target Lost");
            }
        }
        sleep(500);
        intake.setPower(1);
        transfer.setPower(-1);
        sleep(time);
        intake.setPower(0);
        transfer.setPower(0);
        flywheel.setPower(0);
    }
    public double getDistanceMeters(double offset)/*Offset should be in Degrees*/
    {
        return hiveHeight/Math.sin(cameraAngle+(offset*(Math.PI/180)));

//        return 0.0;
    }

}



