package com.quantumclient;

import com.quantumclient.module.ModuleManager;
import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class  QuantumClient implements ModInitializer {

    public static final String MOD_ID = "quantumclient";
    public static final String MOD_NAME = "QuantumClient";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static QuantumClient INSTANCE;

    public ModuleManager moduleManager;

    @Override
    public void onInitialize() {
        INSTANCE = this;

        LOGGER.info(MOD_NAME + " initialized!");

        moduleManager = new ModuleManager();
    }
}