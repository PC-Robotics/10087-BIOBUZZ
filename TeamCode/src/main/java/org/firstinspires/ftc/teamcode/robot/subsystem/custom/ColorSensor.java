package org.firstinspires.ftc.teamcode.robot.subsystem.custom;

import static org.firstinspires.ftc.robotcore.external.BlocksOpModeCompanion.telemetry;

import android.graphics.Color;

import com.qualcomm.robotcore.hardware.NormalizedColorSensor;
import com.qualcomm.robotcore.hardware.NormalizedRGBA;

import org.firstinspires.ftc.teamcode.robot.Robot;
import org.firstinspires.ftc.teamcode.robot.Subsystem;

public class ColorSensor extends Subsystem {
    private NormalizedColorSensor colorSensor;
    private float[] hsv = new float[3];
    private float gain = 10;
    private float colorBuffer = 20;

    public ColorSensor(Robot robot, NormalizedColorSensor colorSensor){
        super(robot);
        this.colorSensor = colorSensor;
        colorSensor.setGain(gain);
    }

    public String getBall(){
        NormalizedRGBA colors = colorSensor.getNormalizedColors();
        Color.colorToHSV(colors.toColor(), hsv);

        if(hsv[0]<=35 || hsv[0] >= 300) return "RED";
        else if (hsv[0] >= 150) return "BLUE";
        else return "YELLOW";
    }

    @Override
    public void loop(){
        addToTelemetry("Hue", hsv[0]);
        addToTelemetry("Ball", getBall());
    }

}
