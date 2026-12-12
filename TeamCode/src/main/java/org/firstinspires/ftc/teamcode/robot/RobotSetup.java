package org.firstinspires.ftc.teamcode.robot;

import static com.qualcomm.robotcore.hardware.DcMotor.ZeroPowerBehavior.BRAKE;

import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.IMU;
import com.qualcomm.robotcore.hardware.NormalizedColorSensor;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;
import com.qualcomm.robotcore.hardware.Servo;

/*
 * This class handles the hardware of the robot.
 */
public class RobotSetup {

    /*
     * Declaring hardware objects.
     */
    public DcMotor leftFrontDrive, rightFrontDrive, leftBackDrive, rightBackDrive;
    public DcMotorEx topIntakeMotor, bottomIntakeMotor;
    public Servo transferServo;
    public CRServo transferCRServo1, transferCRServo2;
    public NormalizedColorSensor sensor1, sensor2;
    public DcMotorEx flywheel;
    public Servo alternatorServo;

    public IMU imu = null;
    public GoBildaPinpointDriver odo = null;

    /*
     * Constant for IMU parameters.
     */
    private final IMU.Parameters parameters = new IMU.Parameters(new RevHubOrientationOnRobot(
            RevHubOrientationOnRobot.LogoFacingDirection.LEFT,
            RevHubOrientationOnRobot.UsbFacingDirection.UP
    ));
    public void init(HardwareMap hardwareMap) {
        /*
         * Initialize the hardware variables. Note that the strings used here as parameters
         * to 'get' must correspond to the names assigned during the robot configuration
         * step.
         */
        leftFrontDrive = hardwareMap.get(DcMotor.class, "left_front_drive");
        rightFrontDrive = hardwareMap.get(DcMotor.class, "right_front_drive");
        leftBackDrive = hardwareMap.get(DcMotor.class, "left_back_drive");
        rightBackDrive = hardwareMap.get(DcMotor.class, "right_back_drive");
        topIntakeMotor = hardwareMap.get(DcMotorEx.class, "topIntake");
        bottomIntakeMotor = hardwareMap.get(DcMotorEx.class, "bottomIntake");
        transferServo = hardwareMap.get(Servo.class, "transfer");
        sensor1 = hardwareMap.get(NormalizedColorSensor.class, "sensor1");
        sensor2 = hardwareMap.get(NormalizedColorSensor.class, "sensor2");
        imu = hardwareMap.get(IMU.class, "imu");
        odo = hardwareMap.get(GoBildaPinpointDriver.class, "odo");
        flywheel = hardwareMap.get(DcMotorEx.class, "flywheel");
        alternatorServo = hardwareMap.get(Servo.class, "alternator");
        transferCRServo1 = hardwareMap.get(CRServo.class, "transferCRServo1");
        transferCRServo2 = hardwareMap.get(CRServo.class, "transferCRServo2");


        /*
         * To drive forward, most robots need the motor on one side to be reversed,
         * because the axles point in opposite directions. Pushing the left stick forward
         * MUST make robot go forward. So adjust these two lines based on your first test drive.
         *
         * Front wheels have been inverted to account for the 90 degree bends.
         */
        leftFrontDrive.setDirection(DcMotor.Direction.FORWARD);
        rightFrontDrive.setDirection(DcMotor.Direction.FORWARD);
        leftBackDrive.setDirection(DcMotor.Direction.FORWARD);
        rightBackDrive.setDirection(DcMotor.Direction.REVERSE);
        transferCRServo2.setDirection(DcMotor.Direction.REVERSE);

        /*
         * Here we set our launcher to the RUN_USING_ENCODER run mode.
         * If you notice that you have no control over the velocity of the motor, it just jumps
         * right to a number much higher than your set point, make sure that your encoders are plugged
         * into the port right beside the motor itself. And that the motors polarity is consistent
         * through any wiring.
         */
        topIntakeMotor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        bottomIntakeMotor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);

        leftFrontDrive.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        rightFrontDrive.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        leftBackDrive.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        rightBackDrive.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);

        /*
         * Setting the PIDF coefficients for the flywheels
         */
        //topIntakeMotor.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, new PIDFCoefficients(280, 0, 0, 12.1));
        //bottomIntakeMotor.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, new PIDFCoefficients(280, 0, 0, 12.1));
        flywheel.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, new PIDFCoefficients(280, 0, 0, 12.1));

        /*
         * Setting intake and flywheel directions
         */
        topIntakeMotor.setDirection(DcMotorSimple.Direction.REVERSE);
        bottomIntakeMotor.setDirection(DcMotorSimple.Direction.FORWARD);
        flywheel.setDirection(DcMotorSimple.Direction.REVERSE);


        /*
         * Setting zeroPowerBehavior to BRAKE enables a "brake mode". This causes the motor to
         * slow down much faster when it is coasting. This creates a much more controllable
         * drivetrain. As the robot stops much quicker.
         */
        leftFrontDrive.setZeroPowerBehavior(BRAKE);
        rightFrontDrive.setZeroPowerBehavior(BRAKE);
        leftBackDrive.setZeroPowerBehavior(BRAKE);
        rightBackDrive.setZeroPowerBehavior(BRAKE);

        topIntakeMotor.setZeroPowerBehavior(BRAKE);
        bottomIntakeMotor.setZeroPowerBehavior(BRAKE);

        /*
         * Initializing the IMU
         */
        imu.initialize(parameters);
    }
}
