package org.firstinspires.ftc.teamcode.robot.subsystem.custom;

import static org.firstinspires.ftc.teamcode.constants.HardwareConstants.NECTAR_VELOCITY;
import static org.firstinspires.ftc.teamcode.constants.HardwareConstants.POLLEN_VELOCITY;

import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.constants.HardwareConstants;
import org.firstinspires.ftc.teamcode.robot.Robot;
import org.firstinspires.ftc.teamcode.robot.Subsystem;

public class Transfer extends Subsystem {
    private final Servo servo;
    private final ColorSensor sensor1, sensor2;
    //    private final ToggleCRServo servo1,servo2;
    private final Shooter shooter;
    public final BallType[] queue = new BallType[3];
    private double servoPos;
    private boolean sensorActive;
    private final ElapsedTime timer = new ElapsedTime();
    private double ballDetectTime = -1;


    public Transfer(Robot robot, Servo servo, ColorSensor sensor1, ColorSensor sensor2, Shooter shooter){
        super(robot);
        this.servo = servo;
        this.sensor1 = sensor1;
        this.sensor2 = sensor2;
        this.shooter = shooter;
        timer.reset();
    }
    public BallType getTypeAtIndex(int index){
        return queue[index];
    }

    public void updateSensor(){
        if(sensor1.isBall() || sensor2.isBall()) queue[0] = sensor1.getBall();
    }

    public void incrementTransfer(){
        sensorActive = false;
        timer.reset();
        queue[2] = queue[1];
        queue[1] = queue[0];
        queue[0] = null;
        servo.setPosition(servoPos += 0.053);
        alternateShooter();
        setBootsRunning(false);

//        setShooter(queue[2] != null);
    }
    public void decrementTransfer(){
        queue[0] = queue[1];
        queue[1] = queue[2];
        queue[2] = null;
        servo.setPosition(servoPos -= 0.053
        );
    }
    public void toggleSensor(){
        sensorActive = !sensorActive;
    }
    public void toggleShooter(){
        shooter.toggleShooter();
    }
    public void setShooter(boolean on){
        shooter.setShooterRunning(on);
    }

    public void alternateShooter(){
        if(queue[2] != null) {
            robot.shooter.setSize(queue[2]);
            if(queue[2] == BallType.NECTAR){
                HardwareConstants.FLYWHEEL_TARGET_VELOCITY = NECTAR_VELOCITY;
                robot.shooter.setShooterRunning(true);
            }else{
                HardwareConstants.FLYWHEEL_TARGET_VELOCITY = POLLEN_VELOCITY;
                robot.shooter.setShooterRunning(true);
            }
        }

    }

    public void reload(){
        servoPos = 0.025;
        servo.setPosition(servoPos);
        queue[0] = null;
        queue[1] = null;
        queue[2] = null;
    }

    public void toggleBoots(){
        robot.transferServo1.toggle();
        robot.transferServo2.toggle();
    }
    public void setBootsRunning(boolean on){
        robot.transferServo1.setRunning(on);
        robot.transferServo2.setRunning(on);
    }

    public boolean isEmpty(){
        return queue[0] == null && queue[1] == null && queue[2] == null;
    }

    @Override
    public void init(){
        servoPos = 0.025;
        queue[0] = BallType.POLLEN;
        queue[1] = BallType.POLLEN;
        queue[2] = BallType.POLLEN;
        sensorActive = false;
    }
    @Override
    public void start(){
        servo.setPosition(servoPos);
        sensorActive = true;
    }
    @Override
    public void loop(){
        //if ball is detected rotate the transfer after 0.2 seconds
        if (sensorActive) {
            updateSensor();
            if ((sensor1.isBall() || sensor2.isBall()) && queue[2] == null)
                if (ballDetectTime < 0) {
                    ballDetectTime = timer.seconds();
                } else if (timer.seconds() - ballDetectTime >= 0.2){
                    incrementTransfer();
                    ballDetectTime = -1;
                }
        }
        //reactivates the sensor 0.4 after incrementing transfer
        else if (timer.seconds() >= 0.4)
            sensorActive = true;

        addToTelemetry("Position 0", queue[0]);
        addToTelemetry("Position 1", queue[1]);
        addToTelemetry("Position 2", queue[2]);
        addToTelemetry("Sensor Active", sensorActive);
        addToTelemetry("Transfer Servo Position", servoPos);
    }
}