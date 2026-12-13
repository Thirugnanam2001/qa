package com.hardware.qa.model;

public record DiskInfo(String name, long sizeBytes, String type, String model, boolean nvme) {}