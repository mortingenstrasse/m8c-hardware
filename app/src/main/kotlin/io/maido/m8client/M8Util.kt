package io.maido.m8client

import android.content.Context
import android.hardware.usb.UsbDevice
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream

object M8Util {

    fun isM8(usbDevice: UsbDevice) = usbDevice.productName == "M8"

    fun copyGameControllerDB(context: Context) {
        copyFile(context, "gamecontrollerdb.txt", openFile(context, "gamecontrollerdb.txt"))
    }

    fun openFile(context: Context, fileName: String): InputStream {
        return context.assets.open(fileName)
    }

    fun copyFile(context: Context, fileName: String, content: InputStream) {
        val destFile = File(context.filesDir, fileName)
        destFile.parentFile?.mkdirs()
        content.use { input ->
            FileOutputStream(destFile).use { out ->
                val buffer = ByteArray(1024)
                var read = input.read(buffer)
                while (read != -1) {
                    out.write(buffer, 0, read)
                    read = input.read(buffer)
                }
                out.flush()
            }
        }
    }
}
