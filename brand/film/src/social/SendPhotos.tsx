import React from 'react';
import { AbsoluteFill, Img, staticFile, useCurrentFrame } from 'remotion';
import { NotchCard } from '../components/NotchCard';
import { ReceivingCard } from '../components/Liftoff';
import { Touch } from '../components/Pointer';
import { linear, ramp, sec, springAt } from '../film/motion';
import { clamp, press, THUMBS } from '../short/Short';
import { color, font } from '../theme';

/**
 * A rough social clip (1080 × 1350, for X): on white, the camera follows one action. Tap Photos on
 * the phone's Home, the photos lift off, the camera rides up with them to the Mac's notch, where
 * they land as "3 photos". Then it pulls back to show both, with one line and the logo.
 */
export const SOCIAL_FPS = 60;
/** Loops: the last frame is the first (the clip winds back to Home at the end). */
export const SOCIAL_SECONDS = 10.6;
export const SOCIAL_SIZE = { width: 1080, height: 1350 };

const FW = 1080;
const FH = 1350;
/** The phone's screen in the world (420 × 933 dp, the designed screens' size). */
const PX = 330;
const PY = 560;
const SW = 420;
const SH = 933;
/** Where things are, in the world. */
const PHOTOS: [number, number] = [PX + 78, PY + 428];
const LINK: [number, number] = [PX + 210, PY + 400];
const NOTCH_Y = 150;
const CARD: [number, number] = [540, NOTCH_Y + 70];

type Shot = { x: number; y: number; z: number; r: number };
const KEYS: [number, Shot][] = [
  [0.0, { x: 540, y: PY + SH / 2, z: 1.15, r: 0 }],
  [1.1, { x: 540, y: PY + SH / 2, z: 1.25, r: 0 }],
  [1.9, { x: PHOTOS[0], y: PHOTOS[1], z: 2.6, r: -2 }],
  [2.6, { x: PHOTOS[0], y: PHOTOS[1], z: 2.7, r: -2 }],
  [3.3, { x: LINK[0], y: LINK[1], z: 1.7, r: 1 }],
  [3.9, { x: LINK[0], y: LINK[1] - 60, z: 1.7, r: 0 }],
  [4.9, { x: CARD[0], y: CARD[1] + 20, z: 2.0, r: 0 }],
  [6.6, { x: CARD[0], y: CARD[1] + 20, z: 2.05, r: 0 }],
  [7.6, { x: 540, y: 980, z: 0.7, r: 0 }],
  [8.7, { x: 540, y: 980, z: 0.72, r: 0 }],
  // Back to the opening shot, so the loop is seamless.
  [10.6, { x: 540, y: PY + SH / 2, z: 1.15, r: 0 }],
];

/** The camera's raw path: straight moves from key to key (zoom in log space). Wraps around the end. */
const rawShot = (t: number): Shot => {
  const T = SOCIAL_SECONDS;
  let u = ((t % T) + T) % T;
  let i = 0;
  while (i < KEYS.length - 2 && u > KEYS[i + 1][0]) i++;
  const [t0, a] = KEYS[i];
  const [t1, b] = KEYS[i + 1];
  const k = clamp((u - t0) / (t1 - t0));
  const m = (p: number, q: number) => p + (q - p) * k;
  return { x: m(a.x, b.x), y: m(a.y, b.y), z: Math.exp(m(Math.log(a.z), Math.log(b.z))), r: 0 };
};

/**
 * The camera at time t: the raw path softened over ±0.6 s (a Gaussian, σ 0.28 s), like a camera
 * gliding on a slider. Averaging can't overshoot, so it never drifts past a framing and back, and
 * because the path wraps, the first and last frames are the same and the clip loops cleanly.
 */
const SIGMA = 0.28;
const WEIGHTS = Array.from({ length: 73 }, (_, k) => Math.exp(-(((k - 36) / 60) ** 2) / (2 * SIGMA * SIGMA)));
const WSUM = WEIGHTS.reduce((a, b) => a + b, 0);
const shotAt = (t: number): Shot => {
  let x = 0, y = 0, lz = 0;
  WEIGHTS.forEach((w, k) => {
    const sh = rawShot(t + (k - 36) / 60);
    x += w * sh.x; y += w * sh.y; lz += w * Math.log(sh.z);
  });
  return { x: x / WSUM, y: y / WSUM, z: Math.exp(lz / WSUM), r: 0 };
};

const easeOut = (v: number) => 1 - Math.pow(1 - clamp(v), 3);
const easeInOut = (v: number) => { const x = clamp(v); return x < 0.5 ? 4 * x * x * x : 1 - Math.pow(-2 * x + 2, 3) / 2; };
/** The wind-back at the end: text out, card back into the notch, the sheet down to Home. */
const BACK = 8.85;

const TAP = 2.15;
const SWITCH = 2.55;
const FLY = [2.5, 4.7] as const;
const LAND = 4.6;

export const SendPhotos: React.FC = () => {
  const t = useCurrentFrame() / SOCIAL_FPS;
  const s = shotAt(t);
  // The sending screen slides up over Home like a sheet.
  const back = easeInOut((t - BACK) / 1.1);
  const toSend = easeOut((t - SWITCH) / 0.55) * (1 - back);
  const chipDown = press(t, TAP).press;
  const card = springAt(sec(t), LAND - 0.15, 'bouncy') * (1 - easeInOut((t - (BACK - 0.15)) / 0.6));
  // One progress for both ends: the phone counts up from the tap, the Mac card shows the same.
  const progress = linear(sec(t), SWITCH + 0.2, LAND + 1.2);
  const sent = ramp(sec(t), LAND + 1.2, LAND + 1.5);
  const outro = easeOut((t - 7.2) / 0.8) * (1 - easeInOut((t - 8.55) / 0.45));

  return (
    <AbsoluteFill style={{ background: '#ffffff', overflow: 'hidden' }}>

      {/* The world, moved by the camera. */}
      <div style={{ position: 'absolute', left: 0, top: 0, transformOrigin: '0 0', transform: `translate(${FW / 2 - s.x * s.z}px, ${FH / 2 - s.y * s.z}px) scale(${s.z}) rotate(${s.r}deg)` }}>
        {/* The top edge of a Mac screen, with its notch. */}
        <div style={{ position: 'absolute', left: 60, top: NOTCH_Y - 14, width: 960, height: 14, borderRadius: '14px 14px 0 0', background: '#111' }} />
        <div style={{ position: 'absolute', left: 540 - 93, top: NOTCH_Y, width: 186, height: 32, borderRadius: '0 0 16px 16px', background: '#111' }} />
        <div style={{ position: 'absolute', left: 60, top: NOTCH_Y - 40, width: 960, textAlign: 'center', fontFamily: font.body, fontSize: 14, fontWeight: 600, color: '#9aa29e', letterSpacing: 2 }}>YOUR MAC</div>

        {/* The card dropping out of the notch. */}
        {card > 0.01 && (
          <div style={{ position: 'absolute', left: 540 - 200, top: NOTCH_Y, width: 400, filter: 'drop-shadow(0 18px 30px rgba(0,0,0,.25))' }}>
            <NotchCard open={card}>
              <ReceivingCard t={Math.max(0, t - LAND)} doneAt={1.25} progress={progress} from="Pixel 9" summary={progress >= 1 ? '3 photos · 7.2 MB' : `${(7.2 * progress).toFixed(1)} of 7.2 MB`} thumbs={THUMBS} />
            </NotchCard>
          </div>
        )}

        {/* The phone. */}
        <div style={{ position: 'absolute', left: PX - 14, top: PY - 14, width: SW + 28, height: SH + 28, borderRadius: 64, background: '#101413', boxShadow: '0 50px 90px -30px rgba(11,60,40,.45), 0 0 0 2px #2a312e inset' }}>
          <div style={{ position: 'absolute', left: 14, top: 14, width: SW, height: SH, borderRadius: 52, overflow: 'hidden' }}>
            <Img src={staticFile('screens/01-home.png')} style={{ position: 'absolute', inset: 0, width: SW, height: SH, transform: `scale(${1 - 0.05 * toSend})`, filter: `brightness(${1 - 0.5 * toSend})` }} />
            {/* The Photos chip pressing in. */}
            {chipDown > 0 && <div style={{ position: 'absolute', left: 16, top: 405, width: 124, height: 46, borderRadius: 99, background: `rgba(0,0,0,${0.25 * chipDown})` }} />}
            {toSend > 0 && (
              <div style={{ position: 'absolute', inset: 0, transform: `translateY(${(1 - toSend) * SH}px)`, borderRadius: 40, overflow: 'hidden' }}>
                <Img src={staticFile('screens/03-send.png')} style={{ position: 'absolute', inset: 0, width: SW, height: SH }} />
                {/* The live percentage over the picture's own, then "Sent". */}
                <div style={{ position: 'absolute', left: 30, right: 30, top: 548, height: 100, background: '#000', display: 'flex', alignItems: 'baseline', justifyContent: 'center', gap: 10, fontFamily: font.body, color: '#fff' }}>
                  {sent < 1 && (
                    <div style={{ display: 'flex', alignItems: 'baseline', gap: 10, opacity: 1 - sent, position: 'absolute', top: 6 }}>
                      <span style={{ fontWeight: 600, fontSize: 64, letterSpacing: -1, fontVariantNumeric: 'tabular-nums' }}>{Math.round(progress * 100)}</span>
                      <span style={{ fontWeight: 600, fontSize: 28, marginLeft: -8 }}>%</span>
                      <span style={{ fontWeight: 500, fontSize: 16, color: 'rgba(255,255,255,.6)' }}>{(7.2 * progress).toFixed(1)} of 7.2 MB</span>
                    </div>
                  )}
                  {sent > 0 && (
                    <div style={{ position: 'absolute', top: 18, fontWeight: 700, fontSize: 52, color: color.mint, opacity: sent, transform: `scale(${0.9 + 0.1 * sent})` }}>✓ Sent</div>
                  )}
                </div>
              </div>
            )}
          </div>
          <div style={{ position: 'absolute', top: 30, left: '50%', width: 16, height: 16, marginLeft: -8, borderRadius: '50%', background: '#050707' }} />
        </div>

        {/* The finger on Photos. */}
        {t > TAP - 0.3 && t < TAP + 0.7 && (
          <div style={{ position: 'absolute', left: PHOTOS[0] - 28, top: PHOTOS[1] - 28, opacity: 1 - ramp(sec(t), TAP + 0.45, TAP + 0.7) }}>
            <Touch press={press(t, TAP).press} ring={press(t, TAP).ring} size={56} />
          </div>
        )}

        {/* Three photos flying from the chip up to the notch: what the camera follows. */}
        {[0, 1, 2].map((j) => {
          const u = clamp((t - FLY[0] - j * 0.12) / (FLY[1] - FLY[0]));
          if (u <= 0 || u >= 1) return null;
          const e = u < 0.5 ? 2 * u * u : 1 - Math.pow(-2 * u + 2, 2) / 2;
          const [ax, ay] = PHOTOS;
          const [bx, by] = CARD;
          const cx = ax + 260;
          const cy = (ay + by) / 2;
          const x = (1 - e) * (1 - e) * ax + 2 * (1 - e) * e * cx + e * e * bx;
          const y = (1 - e) * (1 - e) * ay + 2 * (1 - e) * e * cy + e * e * by;
          // Pops out of the button, then shrinks as it nears the Mac.
          const pop = easeOut((t - FLY[0] - j * 0.12) / 0.3);
          const size = 70 * (0.5 + 0.5 * pop) * (1 - 0.55 * e);
          return (
            <div key={j} style={{ position: 'absolute', left: x - size / 2, top: y - size / 2, width: size, height: size, borderRadius: 10, border: '3px solid #fff', background: `linear-gradient(135deg, ${THUMBS[j]})`, transform: `rotate(${(1 - e) * (j - 1) * 12}deg)`, boxShadow: '0 10px 24px rgba(0,0,0,.25)', opacity: u > 0.92 ? (1 - u) / 0.08 : 1 }} />
          );
        })}
      </div>

      {/* The line, once the camera has pulled back. */}
      <div style={{ position: 'absolute', left: 0, right: 0, bottom: 96, textAlign: 'center', opacity: outro, transform: `translateY(${(1 - outro) * 24}px)`, filter: `blur(${(1 - outro) * 10}px)` }}>
        <div style={{ fontFamily: font.body, fontWeight: 800, fontSize: 64, letterSpacing: -1.5, color: '#0b0f0d' }}>
          Photos to your Mac. <span style={{ color: color.onPale }}>One tap.</span>
        </div>
        <div style={{ marginTop: 14, fontFamily: font.body, fontWeight: 600, fontSize: 30, color: '#5b615e' }}>Lync · lyncapp.vercel.app</div>
      </div>
    </AbsoluteFill>
  );
};
