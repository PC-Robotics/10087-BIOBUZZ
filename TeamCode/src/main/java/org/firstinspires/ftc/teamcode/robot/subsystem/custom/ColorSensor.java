package org.firstinspires.ftc.teamcode.robot.subsystem.custom;
import android.graphics.Color;

import com.qualcomm.robotcore.hardware.DistanceSensor;
import com.qualcomm.robotcore.hardware.NormalizedColorSensor;
import com.qualcomm.robotcore.hardware.NormalizedRGBA;
import com.qualcomm.robotcore.hardware.SwitchableLight;

import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.teamcode.robot.Robot;
import org.firstinspires.ftc.teamcode.robot.Subsystem;

public class ColorSensor extends Subsystem {
    private NormalizedColorSensor colorSensor;
    private float[] hsv = new float[3];
    private float gain = 10;
    private final double DISTANCE_THRESHOLD = 2;

    public ColorSensor(Robot robot, NormalizedColorSensor colorSensor){
        super(robot);
        this.colorSensor = colorSensor;
        colorSensor.setGain(gain);
        //((SwitchableLight)colorSensor).enableLight(true); the robot can't do this, type can not be cast.
    }

    public BallType getBall(){
        NormalizedRGBA colors = colorSensor.getNormalizedColors();
        Color.colorToHSV(colors.toColor(), hsv);

        if(hsv[0]<=35 || hsv[0] >= 300) return BallType.NECTAR; // Red Nectar
        else if (hsv[0] >= 150) return BallType.NECTAR; // Blue Nectar
        else return BallType.POLLEN; // Pollen
    }

    public boolean isBall(){
        double distance = ((DistanceSensor) colorSensor).getDistance(DistanceUnit.CM);
        return distance < DISTANCE_THRESHOLD;
    }

    @Override
    public void loop(){
        addToTelemetry("Hue", hsv[0]);
        if(isBall()) addToTelemetry("Ball", getBall());
        else addToTelemetry("Ball", "None");
        addToTelemetry("Distance", ((DistanceSensor) colorSensor).getDistance(DistanceUnit.CM));

    }

}
