package com.expiryengine.persistence;
import com.expiryengine.domain.*; import com.expiryengine.service.Inventory;
import java.io.*; import java.time.LocalDate; import java.util.*;
public class CsvUtil {
    private static String esc(String s){ return s==null?"":s.replace(",",";"); }
}