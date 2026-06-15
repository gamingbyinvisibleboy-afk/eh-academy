'use strict';

const Redis = require('ioredis');

const EVENTS = Object.freeze({
  LESSON_COMPLETED:   'lesson_completed',
  XP_AWARDED:         'xp_awarded',
  BADGE_EARNED:       'badge_earned',
  LEAGUE_RESET:       'league_reset',
  CHALLENGE_PROGRESS: 'challenge_progress',
  MISSION_COMPLETED:  'mission_completed',
  STREAK_EXTENDED:    'streak_extended',
  STREAK_BROKEN:      'streak_broken',
  PURCHASE_VERIFIED:  'purchase_verified',
  ACCOUNT_DELETED:    'account_deleted',
});

class EventBus {
  constructor() {
    this.pub = new Redis(process.env.REDIS_URL);
    this.sub = new Redis(process.env.REDIS_URL);
    this._handlers = new Map();

    this.sub.on('message', (channel, message) => {
      const handlers = this._handlers.get(channel) || [];
      const payload = JSON.parse(message);
      handlers.forEach(h => {
        try { h(payload); }
        catch (e) { console.error(`[EventBus] handler error on ${channel}:`, e); }
      });
    });
  }

  async publish(event, payload) {
    const message = JSON.stringify({ event, payload, timestamp: Date.now() });
    await this.pub.publish(event, message);
  }

  subscribe(event, handler) {
    if (!this._handlers.has(event)) {
      this._handlers.set(event, []);
      this.sub.subscribe(event);
    }
    this._handlers.get(event).push(handler);
  }

  unsubscribe(event, handler) {
    const handlers = this._handlers.get(event) || [];
    const idx = handlers.indexOf(handler);
    if (idx > -1) handlers.splice(idx, 1);
  }
}

// Singleton per service process
const eventBus = new EventBus();

module.exports = { eventBus, EVENTS };
