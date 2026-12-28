//! Pure-Rust domain logic for Chronos Clock.
//!
//! This crate holds the scheduling rules that used to live in Kotlin
//! (`IntervalLogic`) so they can be unit-tested on the host without Android.
//! It is deliberately free of Android, JNI and FFI code for now; the UniFFI
//! layer is added on top once this core is verified.

pub mod interval;
