package com.quantumclient.util;

public interface IPlayerMoveC2SPacket {
    void setOnGround(boolean onGround);
    void setX(double x);
    void setY(double y);
    void setZ(double z);
}