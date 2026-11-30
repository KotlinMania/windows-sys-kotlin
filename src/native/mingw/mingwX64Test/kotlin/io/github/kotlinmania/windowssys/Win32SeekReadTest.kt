@file:OptIn(kotlinx.cinterop.ExperimentalForeignApi::class)

package io.github.kotlinmania.windowssys

import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr
import io.github.kotlinmania.windowssys.windows.win32.foundation.GENERIC_READ
import io.github.kotlinmania.windowssys.windows.win32.foundation.GENERIC_WRITE
import io.github.kotlinmania.windowssys.windows.win32.foundation.INVALID_HANDLE_VALUE
import io.github.kotlinmania.windowssys.windows.win32.foundation.closeHandle
import io.github.kotlinmania.windowssys.windows.win32.foundation.getLastError
import io.github.kotlinmania.windowssys.windows.win32.storage.filesystem.FILE_ATTRIBUTE_NORMAL
import io.github.kotlinmania.windowssys.windows.win32.storage.filesystem.FILE_BEGIN
import io.github.kotlinmania.windowssys.windows.win32.storage.filesystem.OPEN_EXISTING
import io.github.kotlinmania.windowssys.windows.win32.storage.filesystem.createFileW
import io.github.kotlinmania.windowssys.windows.win32.storage.filesystem.readFile
import io.github.kotlinmania.windowssys.windows.win32.storage.filesystem.setFilePointerEx
import io.github.kotlinmania.windowssys.windows.win32.storage.filesystem.writeFile
import io.github.kotlinmania.windowssys.windows.win32.system.io.deviceIoControl
import io.github.kotlinmania.windowssys.windows.win32.system.ioctl.FSCTL_SET_SPARSE
import kotlinx.cinterop.ByteVar
import kotlinx.cinterop.LongVar
import kotlinx.cinterop.UIntVar
import kotlinx.cinterop.UShortVar
import kotlinx.cinterop.alloc
import kotlinx.cinterop.allocArray
import kotlinx.cinterop.get
import kotlinx.cinterop.memScoped
import kotlinx.cinterop.ptr
import kotlinx.cinterop.value
import kotlinx.cinterop.wcstr
import platform.windows.DeleteFileW
import platform.windows.GetTempFileNameW
import platform.windows.GetTempPathW
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class Win32SeekReadTest {
    @Test
    fun seeksPastFourGiBAndReadsShortThenEof(): Unit =
        memScoped {
            val directory = allocArray<UShortVar>(260)
            val path = allocArray<UShortVar>(260)
            val dirLength = GetTempPathW(260u, directory)
            assertTrue(dirLength in 1u..259u)
            assertNotEquals(0u, GetTempFileNameW(directory, "km".wcstr.ptr, 0u, path))
            val nullPointer = MutPtr(0L)
            try {
                val file =
                    createFileW(
                        ConstPtr(path.rawValue.toLong()),
                        GENERIC_READ or GENERIC_WRITE,
                        0u,
                        ConstPtr(0L),
                        OPEN_EXISTING,
                        FILE_ATTRIBUTE_NORMAL,
                        nullPointer,
                    )
                assertNotEquals(INVALID_HANDLE_VALUE, file, "CreateFileW: ${getLastError()}")
                assertNotEquals(nullPointer, file)
                try {
                    val count = alloc<UIntVar>()
                    val countPtr = MutPtr(count.ptr.rawValue.toLong())
                    assertNotEquals(
                        0,
                        deviceIoControl(file, FSCTL_SET_SPARSE, ConstPtr(0L), 0u, nullPointer, 0u, countPtr, nullPointer),
                        "FSCTL_SET_SPARSE: ${getLastError()}",
                    )
                    val position = alloc<LongVar>()
                    val positionPtr = MutPtr(position.ptr.rawValue.toLong())
                    val offset = (1L shl 32) + 7L
                    assertNotEquals(0, setFilePointerEx(file, offset, positionPtr, FILE_BEGIN))
                    assertEquals(offset, position.value)

                    val byte = alloc<ByteVar>()
                    byte.value = 79
                    val byteAddress = byte.ptr.rawValue.toLong()
                    assertNotEquals(0, writeFile(file, ConstPtr(byteAddress), 1u, countPtr, nullPointer))
                    assertEquals(1u, count.value)

                    assertNotEquals(0, setFilePointerEx(file, offset, positionPtr, FILE_BEGIN))
                    assertEquals(offset, position.value)
                    val result = allocArray<ByteVar>(2)
                    val resultPtr = MutPtr(result.rawValue.toLong())
                    assertNotEquals(0, readFile(file, resultPtr, 2u, countPtr, nullPointer))
                    assertEquals(1u, count.value)
                    assertEquals(79, result[0].toInt())
                    assertNotEquals(0, readFile(file, resultPtr, 2u, countPtr, nullPointer))
                    assertEquals(0u, count.value)
                } finally {
                    assertNotEquals(0, closeHandle(file))
                }
            } finally {
                assertNotEquals(0, DeleteFileW(path))
            }
        }

    @Test
    fun invalidHandlesReturnFalse(): Unit =
        memScoped {
            val count = alloc<UIntVar>()
            val buffer = alloc<ByteVar>()
            val nullPointer = MutPtr(0L)
            assertEquals(0, setFilePointerEx(INVALID_HANDLE_VALUE, 0L, nullPointer, FILE_BEGIN))
            assertEquals(
                0,
                readFile(
                    INVALID_HANDLE_VALUE,
                    MutPtr(buffer.ptr.rawValue.toLong()),
                    1u,
                    MutPtr(count.ptr.rawValue.toLong()),
                    nullPointer,
                ),
            )
        }
}
