package com.hardware.qa.model;

public record CpuInfo(String model, int cores, int threads, String arch, double mhz) {}