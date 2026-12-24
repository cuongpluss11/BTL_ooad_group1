package vn.edu.vnu.uet.nckh.subsystem.interfaces;

import java.io.InputStream;

public record FileData(String fileName, long sizeBytes, InputStream content) {}
