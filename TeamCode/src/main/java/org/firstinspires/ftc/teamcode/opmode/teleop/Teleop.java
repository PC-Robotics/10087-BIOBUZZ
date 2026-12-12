package org.firstinspires.ftc.teamcode.opmode.teleop;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.constants.HardwareConstants;
import org.firstinspires.ftc.teamcode.robot.Robot;
import org.firstinspires.ftc.teamcode.robot.subsystem.custom.Intake;

@TeleOp(name = "Robot Centric Driving", group = "Teleop")
public class Teleop extends OpMode {
    protected Robot robot;
    protected boolean isFieldCentric = false;

    private ElapsedTime driveTimer = new ElapsedTime();
    private boolean wheelsLocked = false;

    @Override
    /* Code to run ONCE when the driver hits INIT
     *
     * Initializes Robot object.
     */
    public void init(){
        robot = new Robot();
        robot.init(hardwareMap);

        telemetry.addLine("Initialized");
    }

    /* Code to run REPEATEDLY after the driver hits INIT, but before they hit START.
     *
     * As of right now, I have nothing that needs to be done in the initialization loop, but in the
     * future that might be useful, so here the architecture is set up and ready to be used.
     */
    @Override
    public void init_loop(){
        robot.init_loop();
    }

    /* Code to run ONCE when the driver hits START
     */
    @Override
    public void start(){
        robot.start();
        driveTimer.reset();
    }

    //used for timers
    @Override
    public void loop(){
        robot.loop();

        // lock wheels toggle
        if (gamepad1.leftStickButtonWasPressed()) {
            wheelsLocked = !wheelsLocked;
            if (wheelsLocked) {
                robot.PID.lockPosition();
            } else {
                robot.PID.stopHolding();
            }
        }

        // Auto-unlock wheels if driver actively uses drive joysticks
        if (wheelsLocked && (Math.abs(gamepad1.left_stick_x) > 0.1 || Math.abs(gamepad1.left_stick_y) > 0.1 || Math.abs(gamepad1.right_stick_x) > 0.1)) {
            wheelsLocked = false;
            robot.PID.stopHolding();
        }

        if (!wheelsLocked) {
            if (isFieldCentric) {
                robot.drivetrain.fieldCentricDrive(-gamepad1.left_stick_y, gamepad1.left_stick_x, gamepad1.right_stick_x);
            } else {
                robot.drivetrain.drive(-gamepad1.left_stick_y, gamepad1.left_stick_x, gamepad1.right_stick_x);
            }
        }
        if (gamepad1.options) robot.drivetrain.resetYaw();

        // CONTROLS
        if(gamepad1.right_trigger >= Intake.triggerDeadzone){
            robot.intake.setIntake(gamepad1.right_trigger);
        }
        else if(gamepad1.left_trigger >= Intake.triggerDeadzone){
            robot.intake.setIntake(-gamepad1.left_trigger);
        }
        else if (!robot.intake.intakeRunning()){
            robot.intake.setIntake(0);
            robot.intake.setTopIntake(0.4);
        }

        if (gamepad1.dpadUpWasPressed()) robot.transfer.incrementTransfer();
        if (gamepad1.dpadDownWasPressed()) robot.transfer.decrementTransfer();
        if (gamepad1.circleWasPressed()) robot.alternator.toggle();
        if (gamepad1.triangleWasPressed()) robot.transfer.reload();
        if (gamepad1.squareWasPressed()) {
            robot.transferServo1.toggle();
            robot.transferServo2.toggle();
        }
        if(gamepad1.dpadLeftWasPressed()){
            HardwareConstants.FLYWHEEL_TARGET_VELOCITY-=100;
            robot.shooter.setShooterRunning(true);
        }
        if(gamepad1.dpadRightWasPressed()){
            HardwareConstants.FLYWHEEL_TARGET_VELOCITY+=100;
            robot.shooter.setShooterRunning(true);
        }
        if (gamepad1.crossWasPressed()) robot.intake.setIntakeRunning(true, false);
        if (gamepad1.leftBumperWasPressed()) robot.shooter.toggleShooter();
        if (gamepad1.rightBumperWasPressed()) robot.shooter.shoot();


        /*
         * Show the state, motor powers, and servo positions.
         */
        robot.addTelemetry(telemetry);
    }
}