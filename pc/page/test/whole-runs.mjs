// Whole runs of the trained bot in Chromium, compared with Java choice by choice. Takes some minutes for each.
//   node test/whole-runs.mjs 1153:1 1153:64 ...      seed:speed, seeds of java-runs.json

import { launch, serve } from './helper.mjs';
import { difference, JAVA_RUNS, playInPage } from './same.mjs';

const server = await serve();
const browser = await launch();
for (const [seed, speed] of process.argv.slice(2).map((run) => run.split(':'))) {
  const run = await playInPage(browser, server.url, Number(seed), Number(speed));
  const wrong = difference(JAVA_RUNS[seed], run) ?? run.errors[0];
  console.log(`seed ${seed} at speed ${speed}: ${run.score} points, ${run.frames} frames, ${run.directions.length} choices, ${run.pictures} pictures: ${wrong ?? 'the same as in Java'}`);
  if (wrong) process.exitCode = 1;
}
await browser.close();
server.close();
