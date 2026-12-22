#!/usr/bin/env python3
"""
Synthesizes refined, low-latency 16-bit 44.1kHz mono PCM WAV sound cues
for Kanso Sudoku's SoundPool engine.
"""
import math
import os
import random
import struct
import wave

SAMPLE_RATE = 44100
OUT_DIR = os.path.join(
    os.path.dirname(os.path.dirname(os.path.abspath(__file__))),
    "app", "src", "main", "res", "raw"
)


def write_wav(filename: str, samples: list[float]) -> None:
    os.makedirs(OUT_DIR, exist_ok=True)
    path = os.path.join(OUT_DIR, filename)
    with wave.open(path, "wb") as wf:
        wf.setnchannels(1)
        wf.setsampwidth(2)  # 16-bit PCM
        wf.setframerate(SAMPLE_RATE)
        frames = bytearray()
        for s in samples:
            clamped = max(-0.98, min(0.98, s))
            frames.extend(struct.pack("<h", int(clamped * 32767.0)))
        wf.writeframes(bytes(frames))


def attack_env(t: float, attack_sec: float = 0.002) -> float:
    if t >= attack_sec:
        return 1.0
    return 0.5 * (1.0 - math.cos(math.pi * t / attack_sec))


def gen_tap_wood() -> list[float]:
    """Soft wood/ceramic tap (~38 ms) for cell selection."""
    duration = 0.038
    n = int(SAMPLE_RATE * duration)
    out = []
    for i in range(n):
        t = i / SAMPLE_RATE
        att = attack_env(t, 0.0012)
        body = math.sin(2 * math.pi * 640.0 * t) * math.exp(-t * 135.0)
        ceramic = 0.42 * math.sin(2 * math.pi * 1490.0 * t) * math.exp(-t * 240.0)
        knock = 0.25 * math.sin(2 * math.pi * 310.0 * t) * math.exp(-t * 180.0)
        out.append(0.45 * att * (body + ceramic + knock))
    return out


def gen_pluck_marimba() -> list[float]:
    """Crisp marimba/kalimba pluck (~150 ms) on C5 (523.25 Hz) for valid digit entry."""
    duration = 0.155
    n = int(SAMPLE_RATE * duration)
    f0 = 523.25
    out = []
    for i in range(n):
        t = i / SAMPLE_RATE
        att = attack_env(t, 0.0022)
        fundamental = math.sin(2 * math.pi * f0 * t) * math.exp(-t * 24.0)
        octave = 0.18 * math.sin(2 * math.pi * (f0 * 2.0) * t) * math.exp(-t * 42.0)
        # Characteristic marimba bar 4th harmonic transient
        bar_overtone = 0.32 * math.sin(2 * math.pi * (f0 * 3.98) * t) * math.exp(-t * 95.0)
        tine_sparkle = 0.10 * math.sin(2 * math.pi * (f0 * 6.1) * t) * math.exp(-t * 170.0)
        fade_tail = max(0.0, 1.0 - (t / duration) ** 6)
        out.append(0.56 * att * fade_tail * (fundamental + octave + bar_overtone + tine_sparkle))
    return out


def gen_thud_mistake() -> list[float]:
    """Muted low felt thud (~125 ms) for conflict/mistake entry."""
    duration = 0.125
    n = int(SAMPLE_RATE * duration)
    out = []
    phase = 0.0
    for i in range(n):
        t = i / SAMPLE_RATE
        att = attack_env(t, 0.003)
        # Pitch drops smoothly from 150 Hz down to 82 Hz
        freq = 82.0 + 68.0 * math.exp(-t * 45.0)
        phase += 2 * math.pi * freq / SAMPLE_RATE
        sub = math.sin(phase) * math.exp(-t * 32.0)
        warm_second = 0.28 * math.sin(1.95 * phase) * math.exp(-t * 58.0)
        out.append(0.52 * att * (sub + warm_second))
    return out


def gen_chime_complete() -> list[float]:
    """Warm major-add9 chord chime (~540 ms) for row/col/box/puzzle completion."""
    duration = 0.54
    n = int(SAMPLE_RATE * duration)
    # C5, E5, G5, D6 staggered gently like a brushed harp/kalimba chord
    notes = [
        (523.25, 0.000, 0.34),
        (659.25, 0.024, 0.28),
        (783.99, 0.048, 0.24),
        (1174.66, 0.074, 0.18),
    ]
    out = []
    for i in range(n):
        t = i / SAMPLE_RATE
        sample = 0.0
        for freq, onset, amp in notes:
            dt = t - onset
            if dt > 0.0:
                att = attack_env(dt, 0.004)
                tone = math.sin(2 * math.pi * freq * dt) * math.exp(-dt * 6.8)
                harmonic = 0.22 * math.sin(2 * math.pi * (freq * 2.0) * dt) * math.exp(-dt * 14.0)
                sample += amp * att * (tone + harmonic)
        fade_out = max(0.0, 1.0 - max(0.0, (t - 0.40) / 0.14))
        out.append(0.62 * sample * fade_out)
    return out


def gen_tick_paper() -> list[float]:
    """Subtle paper/pencil tick (~24 ms) for pencil marks and undo."""
    duration = 0.024
    n = int(SAMPLE_RATE * duration)
    rng = random.Random(2026)
    prev_noise = 0.0
    out = []
    for i in range(n):
        t = i / SAMPLE_RATE
        att = attack_env(t, 0.0009)
        raw_noise = rng.uniform(-1.0, 1.0)
        # Simple high-frequency paper brush filter
        hp_noise = raw_noise - 0.72 * prev_noise
        prev_noise = raw_noise
        crisp = 0.48 * hp_noise * math.exp(-t * 250.0)
        tip = 0.52 * math.sin(2 * math.pi * 1780.0 * t) * math.exp(-t * 230.0)
        out.append(0.34 * att * (crisp + tip))
    return out


def main() -> None:
    write_wav("tap_wood.wav", gen_tap_wood())
    write_wav("pluck_marimba.wav", gen_pluck_marimba())
    write_wav("thud_mistake.wav", gen_thud_mistake())
    write_wav("chime_complete.wav", gen_chime_complete())
    write_wav("tick_paper.wav", gen_tick_paper())
    print(f"Generated 5 WAV assets in {OUT_DIR}")


if __name__ == "__main__":
    main()
