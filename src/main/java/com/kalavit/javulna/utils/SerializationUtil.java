/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.kalavit.javulna.utils;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InvalidClassException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.ObjectStreamClass;
import java.util.Arrays;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 *
 * @author peti
 */
public class SerializationUtil {

    private static final Logger LOG = LoggerFactory.getLogger(SerializationUtil.class);

    public static byte[] serialize(Object o) {

        ObjectOutputStream out = null;
        try {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            out = new ObjectOutputStream(baos);
            out.writeObject(o);
            out.flush();
            return baos.toByteArray();
        } catch (IOException e) {
            throw new RuntimeException(e);
        } finally {
            try {
                if(out != null){
                    out.close();
                }
            } catch (IOException ex) {
                LOG.error("Error during serialize", ex);
            }
        }
    }

    private static final List<String> ALLOWED_CLASSES = Arrays.asList(
            "com.kalavit.javulna.model.User",
            "com.kalavit.javulna.model.BaseEntity",
            "java.util.Date",
            "java.sql.Timestamp");

    public static Object readUserFromFile(byte[] byteArray) {
        ObjectInputStream ist;
        try {
            ist = new SecureObjectInputStream(new ByteArrayInputStream(byteArray));
            Object obj = ist.readObject();
            return obj;
        } catch (IOException | ClassNotFoundException ex) {
            throw new RuntimeException(ex);
        }

    }

    private static class SecureObjectInputStream extends ObjectInputStream {

        SecureObjectInputStream(ByteArrayInputStream in) throws IOException {
            super(in);
        }

        @Override
        protected Class<?> resolveClass(ObjectStreamClass osc) throws IOException, ClassNotFoundException {
            if (!ALLOWED_CLASSES.contains(osc.getName())) {
                throw new InvalidClassException("Unauthorized deserialization attempt", osc.getName());
            }
            return super.resolveClass(osc);
        }
    }

}
