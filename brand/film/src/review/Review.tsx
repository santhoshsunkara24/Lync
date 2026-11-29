import React from 'react';
import { AbsoluteFill, OffthreadVideo, Sequence, staticFile, useCurrentFrame } from 'remotion';
import { color, font } from '../theme';

/**
 * The video for Play's permission review (1920 × 1080): the phone's settings, then an SMS code and
 * a call reaching the Mac, each after a short title. The Mac recordings show the whole screen; only
 * the caller's phone number on the call card is blurred, while it's showing. Muted. The recordings
 * live in public/review/, which is never committed.
 */
export const REVIEW_FPS = 30;
const W = 1920;
const H = 1080;
const TITLE = 2.2;
type Clip = { file: string; seconds: number; title: string; note: string; mac: boolean; blur?: [number, number][] };
const CLIPS: Clip[] = [
  { file: 'review/1-phone.mp4', seconds: 17.2, mac: false, title: '1. Lync runs in the background', note: 'Codes, Calls and Texts on · Run in background on · its ongoing notification' },
  { file: 'review/2-code-b.mov', seconds: 19.6, mac: true, title: '2. An SMS code reaches the Mac', note: 'The code lands in the notch, copied to the clipboard, ready to paste' },
  // The caller's number is on the notch card in these spans (found frame by frame).
  { file: 'review/3-call-b.mov', seconds: 40.8, mac: true, title: '3. Calls show on the Mac', note: 'Who’s calling, with Answer and Decline, and missed calls', blur: [[0, 6.0], [23.7, 28.9]] },
];
export const REVIEW_SECONDS = CLIPS.reduce((s, c) => s + TITLE + c.seconds, 0) + 1;
export const REVIEW_SIZE = { width: W, height: H };

/** The Mac recording (2940 × 1912), whole, with the caller's number blurred while [blur] says. */
const MacScreen: React.FC<{ clip: Clip }> = ({ clip }) => {
  const t = useCurrentFrame() / REVIEW_FPS;
  const s = 920 / 1912;
  const w = 2940 * s;
  const hide = clip.blur?.some(([a, b]) => t >= a && t <= b);
  // The number on the notch card, in the recording's pixels.
  const n = { x: 1190, y: 84, w: 262, h: 54 };
  return (
    <div style={{ position: 'absolute', left: (W - w) / 2, top: 130, width: w, height: 920, borderRadius: 18, overflow: 'hidden', boxShadow: '0 0 0 2px rgba(255,255,255,.12)' }}>
      <OffthreadVideo muted src={staticFile(clip.file)} style={{ width: w, height: 920 }} />
      {hide && (
        <div style={{ position: 'absolute', left: n.x * s, top: n.y * s, width: n.w * s, height: n.h * s, borderRadius: 8, background: 'rgba(30,30,30,.92)', backdropFilter: 'blur(8px)', display: 'grid', placeItems: 'center', fontFamily: font.body, fontSize: 11, fontWeight: 600, whiteSpace: 'nowrap', color: 'rgba(255,255,255,.75)' }}>
          number hidden
        </div>
      )}
    </div>
  );
};

const Title: React.FC<{ text: string; note: string }> = ({ text, note }) => (
  <AbsoluteFill style={{ background: '#050807', justifyContent: 'center', alignItems: 'center', padding: 120, textAlign: 'center' }}>
    <div style={{ fontFamily: font.body, fontWeight: 700, fontSize: 72, lineHeight: 1.15, color: '#fff' }}>{text}</div>
    <div style={{ fontFamily: font.body, fontWeight: 500, fontSize: 36, lineHeight: 1.3, color: color.mint, marginTop: 24 }}>{note}</div>
  </AbsoluteFill>
);

export const Review: React.FC = () => {
  let at = 0;
  const parts: React.ReactNode[] = [];
  CLIPS.forEach((c, i) => {
    parts.push(
      <Sequence key={`t${i}`} from={Math.round(at * REVIEW_FPS)} durationInFrames={Math.round(TITLE * REVIEW_FPS)}>
        <Title text={c.title} note={c.note} />
      </Sequence>,
    );
    at += TITLE;
    parts.push(
      <Sequence key={`c${i}`} from={Math.round(at * REVIEW_FPS)} durationInFrames={Math.round(c.seconds * REVIEW_FPS)}>
        <AbsoluteFill style={{ background: '#050807' }}>
          <div style={{ position: 'absolute', top: 40, left: 0, right: 0, textAlign: 'center', fontFamily: font.body, fontWeight: 700, fontSize: 44, color: '#fff' }}>{c.title}</div>
          {c.mac ? (
            <MacScreen clip={c} />
          ) : (
            // The phone's own recording (720 × 1600), whole.
            <OffthreadVideo muted src={staticFile(c.file)} style={{ position: 'absolute', left: (W - 414) / 2, top: 130, width: 414, height: 920, borderRadius: 28 }} />
          )}
        </AbsoluteFill>
      </Sequence>,
    );
    at += c.seconds;
  });
  return <AbsoluteFill style={{ background: '#050807' }}>{parts}</AbsoluteFill>;
};
