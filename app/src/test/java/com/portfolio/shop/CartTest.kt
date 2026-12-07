package com.portfolio.shop
import org.junit.Test
import org.junit.Assert.*
class CartTest { @Test fun addsAndRemoves() { assertEquals(2,Cart().add(1).add(1).count); assertEquals(0,Cart().add(1).remove(1).count) } }
