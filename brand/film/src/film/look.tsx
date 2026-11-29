import React, { createContext, useContext } from 'react';

/**
 * The film's look: the original dark one (light on black), or light (ink on white). Only the
 * film's own type, light and backgrounds change; Lync's UI (notch cards, panel, phone screens)
 * stays dark in both, because that's how the app looks. Defaults to dark, so every film that
 * doesn't ask for light (Short, OneTake, Review, SendPhotos) is unchanged.
 */
export type Look = 'dark' | 'light';
const LookContext = createContext<Look>('dark');
export const LookProvider: React.FC<{ look: Look; children: React.ReactNode }> = ({ look, children }) => (
  <LookContext.Provider value={look}>{children}</LookContext.Provider>
);
export const useLight = () => useContext(LookContext) === 'light';

/** Colours for the light look: ink text, a green that reads on white (as on the store screens). */
export const light = {
  bg: '#ffffff',
  ink: '#0b0f0d',
  soft: '#4d5a54',
  faint: 'rgba(11,15,13,0.45)',
  green: '#13875A',
  line: 'rgba(11,15,13,0.1)',
};
