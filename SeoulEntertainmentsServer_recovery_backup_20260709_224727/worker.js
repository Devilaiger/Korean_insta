--9105d7576211ab048433d7d511b3aa89142dac3a790ae3ad496b620018aa
Content-Disposition: form-data; name="worker.js"

var __defProp = Object.defineProperty;
var __getOwnPropNames = Object.getOwnPropertyNames;
var __name = (target, value) => __defProp(target, "name", { value, configurable: true });
var __esm = (fn, res, err) => function __init() {
  if (err) throw err[0];
  try {
    return fn && (res = (0, fn[__getOwnPropNames(fn)[0]])(fn = 0)), res;
  } catch (e) {
    throw err = [e], e;
  }
};
var __export = (target, all) => {
  for (var name in all)
    __defProp(target, name, { get: all[name], enumerable: true });
};

// ../Server_for_Korean_insta/node_modules/unenv/dist/runtime/_internal/utils.mjs
// @__NO_SIDE_EFFECTS__
function createNotImplementedError(name) {
  return new Error(`[unenv] ${name} is not implemented yet!`);
}
// @__NO_SIDE_EFFECTS__
function notImplemented(name) {
  const fn = /* @__PURE__ */ __name(() => {
    throw /* @__PURE__ */ createNotImplementedError(name);
  }, "fn");
  return Object.assign(fn, { __unenv__: true });
}
var init_utils = __esm({
  "../Server_for_Korean_insta/node_modules/unenv/dist/runtime/_internal/utils.mjs"() {
    init_virtual_unenv_global_polyfill_cloudflare_unenv_preset_node_process();
    init_performance2();
    __name(createNotImplementedError, "createNotImplementedError");
    __name(notImplemented, "notImplemented");
  }
});

// ../Server_for_Korean_insta/node_modules/unenv/dist/runtime/node/internal/perf_hooks/performance.mjs
var _timeOrigin, _performanceNow, nodeTiming, PerformanceEntry, PerformanceMark, PerformanceMeasure, PerformanceResourceTiming, PerformanceObserverEntryList, Performance, PerformanceObserver, performance;
var init_performance = __esm({
  "../Server_for_Korean_insta/node_modules/unenv/dist/runtime/node/internal/perf_hooks/performance.mjs"() {
    init_virtual_unenv_global_polyfill_cloudflare_unenv_preset_node_process();
    init_performance2();
    init_utils();
    _timeOrigin = globalThis.performance?.timeOrigin ?? Date.now();
    _performanceNow = globalThis.performance?.now ? globalThis.performance.now.bind(globalThis.performance) : () => Date.now() - _timeOrigin;
    nodeTiming = {
      name: "node",
      entryType: "node",
      startTime: 0,
      duration: 0,
      nodeStart: 0,
      v8Start: 0,
      bootstrapComplete: 0,
      environment: 0,
      loopStart: 0,
      loopExit: 0,
      idleTime: 0,
      uvMetricsInfo: {
        loopCount: 0,
        events: 0,
        eventsWaiting: 0
      },
      detail: void 0,
      toJSON() {
        return this;
      }
    };
    PerformanceEntry = class {
      static {
        __name(this, "PerformanceEntry");
      }
      __unenv__ = true;
      detail;
      entryType = "event";
      name;
      startTime;
      constructor(name, options) {
        this.name = name;
        this.startTime = options?.startTime || _performanceNow();
        this.detail = options?.detail;
      }
      get duration() {
        return _performanceNow() - this.startTime;
      }
      toJSON() {
        return {
          name: this.name,
          entryType: this.entryType,
          startTime: this.startTime,
          duration: this.duration,
          detail: this.detail
        };
      }
    };
    PerformanceMark = class PerformanceMark2 extends PerformanceEntry {
      static {
        __name(this, "PerformanceMark");
      }
      entryType = "mark";
      constructor() {
        super(...arguments);
      }
      get duration() {
        return 0;
      }
    };
    PerformanceMeasure = class extends PerformanceEntry {
      static {
        __name(this, "PerformanceMeasure");
      }
      entryType = "measure";
    };
    PerformanceResourceTiming = class extends PerformanceEntry {
      static {
        __name(this, "PerformanceResourceTiming");
      }
      entryType = "resource";
      serverTiming = [];
      connectEnd = 0;
      connectStart = 0;
      decodedBodySize = 0;
      domainLookupEnd = 0;
      domainLookupStart = 0;
      encodedBodySize = 0;
      fetchStart = 0;
      initiatorType = "";
      name = "";
      nextHopProtocol = "";
      redirectEnd = 0;
      redirectStart = 0;
      requestStart = 0;
      responseEnd = 0;
      responseStart = 0;
      secureConnectionStart = 0;
      startTime = 0;
      transferSize = 0;
      workerStart = 0;
      responseStatus = 0;
    };
    PerformanceObserverEntryList = class {
      static {
        __name(this, "PerformanceObserverEntryList");
      }
      __unenv__ = true;
      getEntries() {
        return [];
      }
      getEntriesByName(_name, _type) {
        return [];
      }
      getEntriesByType(type) {
        return [];
      }
    };
    Performance = class {
      static {
        __name(this, "Performance");
      }
      __unenv__ = true;
      timeOrigin = _timeOrigin;
      eventCounts = /* @__PURE__ */ new Map();
      _entries = [];
      _resourceTimingBufferSize = 0;
      navigation = void 0;
      timing = void 0;
      timerify(_fn, _options) {
        throw createNotImplementedError("Performance.timerify");
      }
      get nodeTiming() {
        return nodeTiming;
      }
      eventLoopUtilization() {
        return {};
      }
      markResourceTiming() {
        return new PerformanceResourceTiming("");
      }
      onresourcetimingbufferfull = null;
      now() {
        if (this.timeOrigin === _timeOrigin) {
          return _performanceNow();
        }
        return Date.now() - this.timeOrigin;
      }
      clearMarks(markName) {
        this._entries = markName ? this._entries.filter((e) => e.name !== markName) : this._entries.filter((e) => e.entryType !== "mark");
      }
      clearMeasures(measureName) {
        this._entries = measureName ? this._entries.filter((e) => e.name !== measureName) : this._entries.filter((e) => e.entryType !== "measure");
      }
      clearResourceTimings() {
        this._entries = this._entries.filter((e) => e.entryType !== "resource" || e.entryType !== "navigation");
      }
      getEntries() {
        return this._entries;
      }
      getEntriesByName(name, type) {
        return this._entries.filter((e) => e.name === name && (!type || e.entryType === type));
      }
      getEntriesByType(type) {
        return this._entries.filter((e) => e.entryType === type);
      }
      mark(name, options) {
        const entry = new PerformanceMark(name, options);
        this._entries.push(entry);
        return entry;
      }
      measure(measureName, startOrMeasureOptions, endMark) {
        let start;
        let end;
        if (typeof startOrMeasureOptions === "string") {
          start = this.getEntriesByName(startOrMeasureOptions, "mark")[0]?.startTime;
          end = this.getEntriesByName(endMark, "mark")[0]?.startTime;
        } else {
          start = Number.parseFloat(startOrMeasureOptions?.start) || this.now();
          end = Number.parseFloat(startOrMeasureOptions?.end) || this.now();
        }
        const entry = new PerformanceMeasure(measureName, {
          startTime: start,
          detail: {
            start,
            end
          }
        });
        this._entries.push(entry);
        return entry;
      }
      setResourceTimingBufferSize(maxSize) {
        this._resourceTimingBufferSize = maxSize;
      }
      addEventListener(type, listener, options) {
        throw createNotImplementedError("Performance.addEventListener");
      }
      removeEventListener(type, listener, options) {
        throw createNotImplementedError("Performance.removeEventListener");
      }
      dispatchEvent(event) {
        throw createNotImplementedError("Performance.dispatchEvent");
      }
      toJSON() {
        return this;
      }
    };
    PerformanceObserver = class {
      static {
        __name(this, "PerformanceObserver");
      }
      __unenv__ = true;
      static supportedEntryTypes = [];
      _callback = null;
      constructor(callback) {
        this._callback = callback;
      }
      takeRecords() {
        return [];
      }
      disconnect() {
        throw createNotImplementedError("PerformanceObserver.disconnect");
      }
      observe(options) {
        throw createNotImplementedError("PerformanceObserver.observe");
      }
      bind(fn) {
        return fn;
      }
      runInAsyncScope(fn, thisArg, ...args) {
        return fn.call(thisArg, ...args);
      }
      asyncId() {
        return 0;
      }
      triggerAsyncId() {
        return 0;
      }
      emitDestroy() {
        return this;
      }
    };
    performance = globalThis.performance && "addEventListener" in globalThis.performance ? globalThis.performance : new Performance();
  }
});

// ../Server_for_Korean_insta/node_modules/unenv/dist/runtime/node/perf_hooks.mjs
var init_perf_hooks = __esm({
  "../Server_for_Korean_insta/node_modules/unenv/dist/runtime/node/perf_hooks.mjs"() {
    init_virtual_unenv_global_polyfill_cloudflare_unenv_preset_node_process();
    init_performance2();
    init_performance();
  }
});

// ../Server_for_Korean_insta/node_modules/@cloudflare/unenv-preset/dist/runtime/polyfill/performance.mjs
var init_performance2 = __esm({
  "../Server_for_Korean_insta/node_modules/@cloudflare/unenv-preset/dist/runtime/polyfill/performance.mjs"() {
    init_perf_hooks();
    if (!("__unenv__" in performance)) {
      const proto = Performance.prototype;
      for (const key of Object.getOwnPropertyNames(proto)) {
        if (key !== "constructor" && !(key in performance)) {
          const desc = Object.getOwnPropertyDescriptor(proto, key);
          if (desc) {
            Object.defineProperty(performance, key, desc);
          }
        }
      }
    }
    globalThis.performance = performance;
    globalThis.Performance = Performance;
    globalThis.PerformanceEntry = PerformanceEntry;
    globalThis.PerformanceMark = PerformanceMark;
    globalThis.PerformanceMeasure = PerformanceMeasure;
    globalThis.PerformanceObserver = PerformanceObserver;
    globalThis.PerformanceObserverEntryList = PerformanceObserverEntryList;
    globalThis.PerformanceResourceTiming = PerformanceResourceTiming;
  }
});

// ../Server_for_Korean_insta/node_modules/unenv/dist/runtime/node/internal/process/hrtime.mjs
var hrtime;
var init_hrtime = __esm({
  "../Server_for_Korean_insta/node_modules/unenv/dist/runtime/node/internal/process/hrtime.mjs"() {
    init_virtual_unenv_global_polyfill_cloudflare_unenv_preset_node_process();
    init_performance2();
    hrtime = /* @__PURE__ */ Object.assign(/* @__PURE__ */ __name(function hrtime2(startTime) {
      const now = Date.now();
      const seconds = Math.trunc(now / 1e3);
      const nanos = now % 1e3 * 1e6;
      if (startTime) {
        let diffSeconds = seconds - startTime[0];
        let diffNanos = nanos - startTime[0];
        if (diffNanos < 0) {
          diffSeconds = diffSeconds - 1;
          diffNanos = 1e9 + diffNanos;
        }
        return [diffSeconds, diffNanos];
      }
      return [seconds, nanos];
    }, "hrtime"), { bigint: /* @__PURE__ */ __name(function bigint() {
      return BigInt(Date.now() * 1e6);
    }, "bigint") });
  }
});

// ../Server_for_Korean_insta/node_modules/unenv/dist/runtime/node/internal/tty/read-stream.mjs
var ReadStream;
var init_read_stream = __esm({
  "../Server_for_Korean_insta/node_modules/unenv/dist/runtime/node/internal/tty/read-stream.mjs"() {
    init_virtual_unenv_global_polyfill_cloudflare_unenv_preset_node_process();
    init_performance2();
    ReadStream = class {
      static {
        __name(this, "ReadStream");
      }
      fd;
      isRaw = false;
      isTTY = false;
      constructor(fd) {
        this.fd = fd;
      }
      setRawMode(mode) {
        this.isRaw = mode;
        return this;
      }
    };
  }
});

// ../Server_for_Korean_insta/node_modules/unenv/dist/runtime/node/internal/tty/write-stream.mjs
var WriteStream;
var init_write_stream = __esm({
  "../Server_for_Korean_insta/node_modules/unenv/dist/runtime/node/internal/tty/write-stream.mjs"() {
    init_virtual_unenv_global_polyfill_cloudflare_unenv_preset_node_process();
    init_performance2();
    WriteStream = class {
      static {
        __name(this, "WriteStream");
      }
      fd;
      columns = 80;
      rows = 24;
      isTTY = false;
      constructor(fd) {
        this.fd = fd;
      }
      clearLine(dir, callback) {
        callback && callback();
        return false;
      }
      clearScreenDown(callback) {
        callback && callback();
        return false;
      }
      cursorTo(x, y, callback) {
        callback && typeof callback === "function" && callback();
        return false;
      }
      moveCursor(dx, dy, callback) {
        callback && callback();
        return false;
      }
      getColorDepth(env2) {
        return 1;
      }
      hasColors(count, env2) {
        return false;
      }
      getWindowSize() {
        return [this.columns, this.rows];
      }
      write(str, encoding, cb) {
        if (str instanceof Uint8Array) {
          str = new TextDecoder().decode(str);
        }
        try {
          console.log(str);
        } catch {
        }
        cb && typeof cb === "function" && cb();
        return false;
      }
    };
  }
});

// ../Server_for_Korean_insta/node_modules/unenv/dist/runtime/node/tty.mjs
var init_tty = __esm({
  "../Server_for_Korean_insta/node_modules/unenv/dist/runtime/node/tty.mjs"() {
    init_virtual_unenv_global_polyfill_cloudflare_unenv_preset_node_process();
    init_performance2();
    init_read_stream();
    init_write_stream();
  }
});

// ../Server_for_Korean_insta/node_modules/unenv/dist/runtime/node/internal/process/node-version.mjs
var NODE_VERSION;
var init_node_version = __esm({
  "../Server_for_Korean_insta/node_modules/unenv/dist/runtime/node/internal/process/node-version.mjs"() {
    init_virtual_unenv_global_polyfill_cloudflare_unenv_preset_node_process();
    init_performance2();
    NODE_VERSION = "22.14.0";
  }
});

// ../Server_for_Korean_insta/node_modules/unenv/dist/runtime/node/internal/process/process.mjs
import { EventEmitter } from "node:events";
var Process;
var init_process = __esm({
  "../Server_for_Korean_insta/node_modules/unenv/dist/runtime/node/internal/process/process.mjs"() {
    init_virtual_unenv_global_polyfill_cloudflare_unenv_preset_node_process();
    init_performance2();
    init_tty();
    init_utils();
    init_node_version();
    Process = class _Process extends EventEmitter {
      static {
        __name(this, "Process");
      }
      env;
      hrtime;
      nextTick;
      constructor(impl) {
        super();
        this.env = impl.env;
        this.hrtime = impl.hrtime;
        this.nextTick = impl.nextTick;
        for (const prop of [...Object.getOwnPropertyNames(_Process.prototype), ...Object.getOwnPropertyNames(EventEmitter.prototype)]) {
          const value = this[prop];
          if (typeof value === "function") {
            this[prop] = value.bind(this);
          }
        }
      }
      // --- event emitter ---
      emitWarning(warning, type, code) {
        console.warn(`${code ? `[${code}] ` : ""}${type ? `${type}: ` : ""}${warning}`);
      }
      emit(...args) {
        return super.emit(...args);
      }
      listeners(eventName) {
        return super.listeners(eventName);
      }
      // --- stdio (lazy initializers) ---
      #stdin;
      #stdout;
      #stderr;
      get stdin() {
        return this.#stdin ??= new ReadStream(0);
      }
      get stdout() {
        return this.#stdout ??= new WriteStream(1);
      }
      get stderr() {
        return this.#stderr ??= new WriteStream(2);
      }
      // --- cwd ---
      #cwd = "/";
      chdir(cwd2) {
        this.#cwd = cwd2;
      }
      cwd() {
        return this.#cwd;
      }
      // --- dummy props and getters ---
      arch = "";
      platform = "";
      argv = [];
      argv0 = "";
      execArgv = [];
      execPath = "";
      title = "";
      pid = 200;
      ppid = 100;
      get version() {
        return `v${NODE_VERSION}`;
      }
      get versions() {
        return { node: NODE_VERSION };
      }
      get allowedNodeEnvironmentFlags() {
        return /* @__PURE__ */ new Set();
      }
      get sourceMapsEnabled() {
        return false;
      }
      get debugPort() {
        return 0;
      }
      get throwDeprecation() {
        return false;
      }
      get traceDeprecation() {
        return false;
      }
      get features() {
        return {};
      }
      get release() {
        return {};
      }
      get connected() {
        return false;
      }
      get config() {
        return {};
      }
      get moduleLoadList() {
        return [];
      }
      constrainedMemory() {
        return 0;
      }
      availableMemory() {
        return 0;
      }
      uptime() {
        return 0;
      }
      resourceUsage() {
        return {};
      }
      // --- noop methods ---
      ref() {
      }
      unref() {
      }
      // --- unimplemented methods ---
      umask() {
        throw createNotImplementedError("process.umask");
      }
      getBuiltinModule() {
        return void 0;
      }
      getActiveResourcesInfo() {
        throw createNotImplementedError("process.getActiveResourcesInfo");
      }
      exit() {
        throw createNotImplementedError("process.exit");
      }
      reallyExit() {
        throw createNotImplementedError("process.reallyExit");
      }
      kill() {
        throw createNotImplementedError("process.kill");
      }
      abort() {
        throw createNotImplementedError("process.abort");
      }
      dlopen() {
        throw createNotImplementedError("process.dlopen");
      }
      setSourceMapsEnabled() {
        throw createNotImplementedError("process.setSourceMapsEnabled");
      }
      loadEnvFile() {
        throw createNotImplementedError("process.loadEnvFile");
      }
      disconnect() {
        throw createNotImplementedError("process.disconnect");
      }
      cpuUsage() {
        throw createNotImplementedError("process.cpuUsage");
      }
      setUncaughtExceptionCaptureCallback() {
        throw createNotImplementedError("process.setUncaughtExceptionCaptureCallback");
      }
      hasUncaughtExceptionCaptureCallback() {
        throw createNotImplementedError("process.hasUncaughtExceptionCaptureCallback");
      }
      initgroups() {
        throw createNotImplementedError("process.initgroups");
      }
      openStdin() {
        throw createNotImplementedError("process.openStdin");
      }
      assert() {
        throw createNotImplementedError("process.assert");
      }
      binding() {
        throw createNotImplementedError("process.binding");
      }
      // --- attached interfaces ---
      permission = { has: /* @__PURE__ */ notImplemented("process.permission.has") };
      report = {
        directory: "",
        filename: "",
        signal: "SIGUSR2",
        compact: false,
        reportOnFatalError: false,
        reportOnSignal: false,
        reportOnUncaughtException: false,
        getReport: /* @__PURE__ */ notImplemented("process.report.getReport"),
        writeReport: /* @__PURE__ */ notImplemented("process.report.writeReport")
      };
      finalization = {
        register: /* @__PURE__ */ notImplemented("process.finalization.register"),
        unregister: /* @__PURE__ */ notImplemented("process.finalization.unregister"),
        registerBeforeExit: /* @__PURE__ */ notImplemented("process.finalization.registerBeforeExit")
      };
      memoryUsage = Object.assign(() => ({
        arrayBuffers: 0,
        rss: 0,
        external: 0,
        heapTotal: 0,
        heapUsed: 0
      }), { rss: /* @__PURE__ */ __name(() => 0, "rss") });
      // --- undefined props ---
      mainModule = void 0;
      domain = void 0;
      // optional
      send = void 0;
      exitCode = void 0;
      channel = void 0;
      getegid = void 0;
      geteuid = void 0;
      getgid = void 0;
      getgroups = void 0;
      getuid = void 0;
      setegid = void 0;
      seteuid = void 0;
      setgid = void 0;
      setgroups = void 0;
      setuid = void 0;
      // internals
      _events = void 0;
      _eventsCount = void 0;
      _exiting = void 0;
      _maxListeners = void 0;
      _debugEnd = void 0;
      _debugProcess = void 0;
      _fatalException = void 0;
      _getActiveHandles = void 0;
      _getActiveRequests = void 0;
      _kill = void 0;
      _preload_modules = void 0;
      _rawDebug = void 0;
      _startProfilerIdleNotifier = void 0;
      _stopProfilerIdleNotifier = void 0;
      _tickCallback = void 0;
      _disconnect = void 0;
      _handleQueue = void 0;
      _pendingMessage = void 0;
      _channel = void 0;
      _send = void 0;
      _linkedBinding = void 0;
    };
  }
});

// ../Server_for_Korean_insta/node_modules/@cloudflare/unenv-preset/dist/runtime/node/process.mjs
var globalProcess, getBuiltinModule, workerdProcess, unenvProcess, exit, features, platform, _channel, _debugEnd, _debugProcess, _disconnect, _events, _eventsCount, _exiting, _fatalException, _getActiveHandles, _getActiveRequests, _handleQueue, _kill, _linkedBinding, _maxListeners, _pendingMessage, _preload_modules, _rawDebug, _send, _startProfilerIdleNotifier, _stopProfilerIdleNotifier, _tickCallback, abort, addListener, allowedNodeEnvironmentFlags, arch, argv, argv0, assert, availableMemory, binding, channel, chdir, config, connected, constrainedMemory, cpuUsage, cwd, debugPort, disconnect, dlopen, domain, emit, emitWarning, env, eventNames, execArgv, execPath, exitCode, finalization, getActiveResourcesInfo, getegid, geteuid, getgid, getgroups, getMaxListeners, getuid, hasUncaughtExceptionCaptureCallback, hrtime3, initgroups, kill, listenerCount, listeners, loadEnvFile, mainModule, memoryUsage, moduleLoadList, nextTick, off, on, once, openStdin, permission, pid, ppid, prependListener, prependOnceListener, rawListeners, reallyExit, ref, release, removeAllListeners, removeListener, report, resourceUsage, send, setegid, seteuid, setgid, setgroups, setMaxListeners, setSourceMapsEnabled, setuid, setUncaughtExceptionCaptureCallback, sourceMapsEnabled, stderr, stdin, stdout, throwDeprecation, title, traceDeprecation, umask, unref, uptime, version, versions, _process, process_default;
var init_process2 = __esm({
  "../Server_for_Korean_insta/node_modules/@cloudflare/unenv-preset/dist/runtime/node/process.mjs"() {
    init_virtual_unenv_global_polyfill_cloudflare_unenv_preset_node_process();
    init_performance2();
    init_hrtime();
    init_process();
    globalProcess = globalThis["process"];
    getBuiltinModule = globalProcess.getBuiltinModule;
    workerdProcess = getBuiltinModule("node:process");
    unenvProcess = new Process({
      env: globalProcess.env,
      hrtime,
      // `nextTick` is available from workerd process v1
      nextTick: workerdProcess.nextTick
    });
    ({ exit, features, platform } = workerdProcess);
    ({
      _channel,
      _debugEnd,
      _debugProcess,
      _disconnect,
      _events,
      _eventsCount,
      _exiting,
      _fatalException,
      _getActiveHandles,
      _getActiveRequests,
      _handleQueue,
      _kill,
      _linkedBinding,
      _maxListeners,
      _pendingMessage,
      _preload_modules,
      _rawDebug,
      _send,
      _startProfilerIdleNotifier,
      _stopProfilerIdleNotifier,
      _tickCallback,
      abort,
      addListener,
      allowedNodeEnvironmentFlags,
      arch,
      argv,
      argv0,
      assert,
      availableMemory,
      binding,
      channel,
      chdir,
      config,
      connected,
      constrainedMemory,
      cpuUsage,
      cwd,
      debugPort,
      disconnect,
      dlopen,
      domain,
      emit,
      emitWarning,
      env,
      eventNames,
      execArgv,
      execPath,
      exitCode,
      finalization,
      getActiveResourcesInfo,
      getegid,
      geteuid,
      getgid,
      getgroups,
      getMaxListeners,
      getuid,
      hasUncaughtExceptionCaptureCallback,
      hrtime: hrtime3,
      initgroups,
      kill,
      listenerCount,
      listeners,
      loadEnvFile,
      mainModule,
      memoryUsage,
      moduleLoadList,
      nextTick,
      off,
      on,
      once,
      openStdin,
      permission,
      pid,
      ppid,
      prependListener,
      prependOnceListener,
      rawListeners,
      reallyExit,
      ref,
      release,
      removeAllListeners,
      removeListener,
      report,
      resourceUsage,
      send,
      setegid,
      seteuid,
      setgid,
      setgroups,
      setMaxListeners,
      setSourceMapsEnabled,
      setuid,
      setUncaughtExceptionCaptureCallback,
      sourceMapsEnabled,
      stderr,
      stdin,
      stdout,
      throwDeprecation,
      title,
      traceDeprecation,
      umask,
      unref,
      uptime,
      version,
      versions
    } = unenvProcess);
    _process = {
      abort,
      addListener,
      allowedNodeEnvironmentFlags,
      hasUncaughtExceptionCaptureCallback,
      setUncaughtExceptionCaptureCallback,
      loadEnvFile,
      sourceMapsEnabled,
      arch,
      argv,
      argv0,
      chdir,
      config,
      connected,
      constrainedMemory,
      availableMemory,
      cpuUsage,
      cwd,
      debugPort,
      dlopen,
      disconnect,
      emit,
      emitWarning,
      env,
      eventNames,
      execArgv,
      execPath,
      exit,
      finalization,
      features,
      getBuiltinModule,
      getActiveResourcesInfo,
      getMaxListeners,
      hrtime: hrtime3,
      kill,
      listeners,
      listenerCount,
      memoryUsage,
      nextTick,
      on,
      off,
      once,
      pid,
      platform,
      ppid,
      prependListener,
      prependOnceListener,
      rawListeners,
      release,
      removeAllListeners,
      removeListener,
      report,
      resourceUsage,
      setMaxListeners,
      setSourceMapsEnabled,
      stderr,
      stdin,
      stdout,
      title,
      throwDeprecation,
      traceDeprecation,
      umask,
      uptime,
      version,
      versions,
      // @ts-expect-error old API
      domain,
      initgroups,
      moduleLoadList,
      reallyExit,
      openStdin,
      assert,
      binding,
      send,
      exitCode,
      channel,
      getegid,
      geteuid,
      getgid,
      getgroups,
      getuid,
      setegid,
      seteuid,
      setgid,
      setgroups,
      setuid,
      permission,
      mainModule,
      _events,
      _eventsCount,
      _exiting,
      _maxListeners,
      _debugEnd,
      _debugProcess,
      _fatalException,
      _getActiveHandles,
      _getActiveRequests,
      _kill,
      _preload_modules,
      _rawDebug,
      _startProfilerIdleNotifier,
      _stopProfilerIdleNotifier,
      _tickCallback,
      _disconnect,
      _handleQueue,
      _pendingMessage,
      _channel,
      _send,
      _linkedBinding
    };
    process_default = _process;
  }
});

// ../Server_for_Korean_insta/node_modules/wrangler/_virtual_unenv_global_polyfill-@cloudflare-unenv-preset-node-process
var init_virtual_unenv_global_polyfill_cloudflare_unenv_preset_node_process = __esm({
  "../Server_for_Korean_insta/node_modules/wrangler/_virtual_unenv_global_polyfill-@cloudflare-unenv-preset-node-process"() {
    init_process2();
    globalThis.process = process_default;
  }
});

// src/utils/crypto.js
var crypto_exports = {};
__export(crypto_exports, {
  base64ToArrayBuffer: () => base64ToArrayBuffer,
  base64UrlDecode: () => base64UrlDecode,
  base64UrlToArrayBuffer: () => base64UrlToArrayBuffer,
  verifyFirebaseToken: () => verifyFirebaseToken
});
async function verifyFirebaseToken(token, env2) {
  try {
    const projectId = env2.FIREBASE_PROJECT_ID || "seoul-entertainments";
    const parts = token.split(".");
    if (parts.length !== 3) return null;
    const header = JSON.parse(base64UrlDecode(parts[0]));
    const payload = JSON.parse(base64UrlDecode(parts[1]));
    const now = Math.floor(Date.now() / 1e3);
    if (payload.exp < now) return null;
    if (payload.iss !== `https://securetoken.google.com/${projectId}`) return null;
    if (payload.aud !== projectId) return null;
    let jwks;
    if (googleCertsCache.certs && Date.now() < googleCertsCache.expiresAt) {
      jwks = googleCertsCache.certs;
    } else {
      const jwksResponse = await fetch("https://www.googleapis.com/service_accounts/v1/jwk/securetoken@system.gserviceaccount.com");
      if (!jwksResponse.ok) {
        throw new Error(`Google JWK fetch failed: ${jwksResponse.status}`);
      }
      jwks = await jwksResponse.json();
      const cacheControl = jwksResponse.headers.get("cache-control") || "";
      const maxAge = Number(cacheControl.match(/max-age=(\d+)/)?.[1] || 3600);
      googleCertsCache = { expiresAt: Date.now() + maxAge * 1e3, certs: jwks };
    }
    const jwk = jwks.keys.find((k) => k.kid === header.kid);
    if (!jwk) return null;
    const publicKey = await crypto.subtle.importKey(
      "jwk",
      jwk,
      { name: "RSASSA-PKCS1-v1_5", hash: { name: "SHA-256" } },
      false,
      ["verify"]
    );
    const data = new TextEncoder().encode(parts[0] + "." + parts[1]);
    const signature = base64UrlToArrayBuffer(parts[2]);
    const isValid = await crypto.subtle.verify("RSASSA-PKCS1-v1_5", publicKey, signature, data);
    return isValid ? { uid: payload.sub, email: payload.email } : null;
  } catch (e) {
    console.error("Token verification error:", e);
    if (env2.DEV_MODE === "true") {
      const parts = token.split(".");
      if (parts.length > 1) {
        const payload = JSON.parse(base64UrlDecode(parts[1]));
        return { uid: payload.sub, email: payload.email || "tester@seoulentertainment.com" };
      }
    }
    return null;
  }
}
function base64UrlDecode(value) {
  return atob(value.replace(/-/g, "+").replace(/_/g, "/").padEnd(Math.ceil(value.length / 4) * 4, "="));
}
function base64UrlToArrayBuffer(value) {
  const binary = base64UrlDecode(value);
  const bytes = new Uint8Array(binary.length);
  for (let i = 0; i < binary.length; i++) {
    bytes[i] = binary.charCodeAt(i);
  }
  return bytes.buffer;
}
function base64ToArrayBuffer(base64) {
  const binaryString = atob(base64);
  const bytes = new Uint8Array(binaryString.length);
  for (let i = 0; i < binaryString.length; i++) {
    bytes[i] = binaryString.charCodeAt(i);
  }
  return bytes.buffer;
}
var googleCertsCache;
var init_crypto = __esm({
  "src/utils/crypto.js"() {
    init_virtual_unenv_global_polyfill_cloudflare_unenv_preset_node_process();
    init_performance2();
    googleCertsCache = { expiresAt: 0, certs: null };
    __name(verifyFirebaseToken, "verifyFirebaseToken");
    __name(base64UrlDecode, "base64UrlDecode");
    __name(base64UrlToArrayBuffer, "base64UrlToArrayBuffer");
    __name(base64ToArrayBuffer, "base64ToArrayBuffer");
  }
});

// worker.js
init_virtual_unenv_global_polyfill_cloudflare_unenv_preset_node_process();
init_performance2();
init_crypto();

// src/utils/helpers.js
init_virtual_unenv_global_polyfill_cloudflare_unenv_preset_node_process();
init_performance2();
function jsonResponse(body, status = 200) {
  return new Response(JSON.stringify(body), {
    status,
    headers: {
      "Content-Type": "application/json",
      "Access-Control-Allow-Origin": "*"
    }
  });
}
__name(jsonResponse, "jsonResponse");
async function generateSHA1Signature(message, secret) {
  const encoder = new TextEncoder();
  const data = encoder.encode(message + secret);
  const hashBuffer = await crypto.subtle.digest("SHA-1", data);
  return Array.from(new Uint8Array(hashBuffer)).map((b) => b.toString(16).padStart(2, "0")).join("");
}
__name(generateSHA1Signature, "generateSHA1Signature");
function compareVersions(v1, v2) {
  const parsePart = /* @__PURE__ */ __name((part) => {
    const match = String(part || "").match(/^([0-9.]+)/);
    return match ? match[1].split(".").map(Number) : [0];
  }, "parsePart");
  const p1 = parsePart(v1);
  const p2 = parsePart(v2);
  const len = Math.max(p1.length, p2.length);
  for (let i = 0; i < len; i++) {
    const val1 = p1[i] || 0;
    const val2 = p2[i] || 0;
    if (val1 !== val2) return val1 - val2;
  }
  return 0;
}
__name(compareVersions, "compareVersions");
function WORKER_URL_FALLBACK(env2) {
  return env2.WORKER_BASE_URL || "https://seoul-insta-premium.workers.dev";
}
__name(WORKER_URL_FALLBACK, "WORKER_URL_FALLBACK");
function getRazorpayCheckoutHtml(uid, email, env2) {
  const keyId = env2.RAZORPAY_KEY_ID || "rzp_test_mockKey123";
  const callbackUrl = `${WORKER_URL_FALLBACK(env2)}/payment/callback`;
  const isMock = keyId === "rzp_test_mockKey123" || keyId.startsWith("rzp_test_mock");
  if (isMock) {
    return `
      <!DOCTYPE html>
      <html>
      <head>
        <title>Premium Checkout (Demo Mode)</title>
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <style>
          body { font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, Helvetica, Arial, sans-serif; background-color: #121212; color: #ffffff; padding: 24px; text-align: center; }
          .checkout-box { background-color: #1e1e1e; border-radius: 12px; padding: 24px; box-shadow: 0 4px 15px rgba(0,0,0,0.5); max-width: 400px; margin: 40px auto 0; text-align: left; }
          h2 { color: #ffffff; font-size: 22px; margin-bottom: 8px; text-align: center; }
          .sub-title { color: #888; text-align: center; margin-bottom: 12px; }
          .price { font-size: 32px; font-weight: bold; color: #FFE259; margin: 20px 0; text-align: center; }
          p { color: #aaaaaa; font-size: 14px; line-height: 1.5; margin-bottom: 24px; text-align: center; }
          .form-group { margin-bottom: 16px; }
          label { display: block; font-size: 12px; color: #888; margin-bottom: 6px; }
          input { width: 100%; box-sizing: border-box; background-color: #292929; border: 1px solid #444; border-radius: 6px; padding: 12px; color: white; font-size: 14px; outline: none; }
          input:focus { border-color: #FFE259; }
          .row { display: flex; gap: 12px; }
          .btn-pay { width: 100%; background: linear-gradient(135deg, #FFE259, #FFA726); color: #121212; padding: 14px; border: none; border-radius: 8px; font-weight: bold; font-size: 16px; cursor: pointer; transition: transform 0.1s; margin-top: 10px; text-align: center; }
          .btn-pay:active { transform: scale(0.98); }
          .hint-box { background-color: #1a2512; border: 1px solid #2e4d1a; border-radius: 6px; padding: 12px; margin-bottom: 20px; font-size: 12px; color: #9bc67e; line-height: 1.4; }
        </style>
      </head>
      <body>
        <div class="checkout-box">
          <h2>Seoul Entertainments</h2>
          <div class="sub-title">Monthly Premium Pass (Test Mode)</div>
          <div class="price">\u20B999.00</div>
          
          <div class="hint-box">
            <strong>\u{1F4B3} Test Card details:</strong><br>
            Use card number: <strong>4111 1111 1111 1111</strong><br>
            Expiry: <strong>12/30</strong>, CVV: <strong>123</strong>
          </div>

          <form id="payment-form" action="${callbackUrl}" method="POST">
            <input type="hidden" name="uid" value="${uid}">
            <input type="hidden" name="razorpay_payment_id" value="pay_mock_${Math.random().toString(36).substring(2, 10)}">
            
            <div class="form-group">
              <label>CARD NUMBER</label>
              <input type="text" id="card-num" placeholder="4111 1111 1111 1111" required>
            </div>
            
            <div class="row">
              <div class="form-group" style="flex: 1;">
                <label>EXPIRY DATE</label>
                <input type="text" placeholder="12/30" required>
              </div>
              <div class="form-group" style="flex: 1;">
                <label>CVV</label>
                <input type="password" placeholder="123" required>
              </div>
            </div>
            
            <button type="submit" class="btn-pay">Simulate Payment</button>
          </form>
        </div>
      </body>
      </html>
    `;
  }
  return `
    <!DOCTYPE html>
    <html>
    <head>
      <title>Premium Checkout</title>
      <meta name="viewport" content="width=device-width, initial-scale=1.0">
      <style>
        body { font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, Helvetica, Arial, sans-serif; background-color: #121212; color: #ffffff; padding: 24px; text-align: center; }
        .checkout-box { background-color: #1e1e1e; border-radius: 12px; padding: 24px; box-shadow: 0 4px 15px rgba(0,0,0,0.5); max-width: 400px; margin: 40px auto 0; }
        h2 { color: #ffffff; font-size: 22px; margin-bottom: 8px; }
        .price { font-size: 32px; font-weight: bold; color: #6c5ce7; margin: 20px 0; }
        p { color: #aaaaaa; font-size: 14px; line-height: 1.5; margin-bottom: 24px; }
        .btn-pay { width: 100%; background: linear-gradient(135deg, #6c5ce7, #8e7bf5); color: white; padding: 14px; border: none; border-radius: 8px; font-weight: bold; font-size: 16px; cursor: pointer; transition: transform 0.1s; }
        .btn-pay:active { transform: scale(0.98); }
      </style>
      <script src="https://checkout.razorpay.com/v1/checkout.js"><\/script>
    </head>
    <body>
      <div class="checkout-box">
        <h2>Seoul Entertainments</h2>
        <div style="color: #888;">Monthly Premium Pass</div>
        <div class="price">\u20B999.00</div>
        <p>Gain unlimited access to all dramas, movies, and enable 15 high-speed downloads per day.</p>
        <button id="rzp-button" class="btn-pay">Pay with Razorpay</button>
      </div>

      <form id="callback-form" action="${callbackUrl}" method="POST" style="display:none;">
        <input type="hidden" name="razorpay_payment_id" id="form-pay-id">
        <input type="hidden" name="razorpay_order_id" id="form-order-id">
        <input type="hidden" name="razorpay_signature" id="form-sig">
        <input type="hidden" name="uid" value="${uid}">
      </form>

      <script>
        var options = {
          "key": "${keyId}",
          "amount": 9900,
          "currency": "INR",
          "name": "Seoul Entertainments",
          "description": "1 Month Premium Subscription",
          "prefill": {
            "email": "${email}"
          },
          "theme": {
            "color": "#6c5ce7"
          },
          "handler": function (response){
            document.getElementById('form-pay-id').value = response.razorpay_payment_id;
            document.getElementById('form-order-id').value = response.razorpay_order_id || "";
            document.getElementById('form-sig').value = response.razorpay_signature || "";
            document.getElementById('callback-form').submit();
          }
        };
        var rzp = new Razorpay(options);
        document.getElementById('rzp-button').onclick = function(e){
          rzp.open();
          e.preventDefault();
        }
        window.onload = function() {
          rzp.open();
        }
      <\/script>
    </body>
    </html>
  `;
}
__name(getRazorpayCheckoutHtml, "getRazorpayCheckoutHtml");

// src/handlers/user.js
init_virtual_unenv_global_polyfill_cloudflare_unenv_preset_node_process();
init_performance2();
async function checkAndMigrateBlocksTable(db) {
  try {
    await db.prepare(`
      CREATE TABLE IF NOT EXISTS KDrama_blocks (
        blocker_username TEXT NOT NULL,
        blocked_username TEXT NOT NULL,
        created_at TEXT DEFAULT (CURRENT_TIMESTAMP),
        PRIMARY KEY (blocker_username, blocked_username)
      )
    `).run();
    await db.prepare(`CREATE INDEX IF NOT EXISTS idx_blocks_blocker ON KDrama_blocks(blocker_username)`).run();
    await db.prepare(`CREATE INDEX IF NOT EXISTS idx_blocks_blocked ON KDrama_blocks(blocked_username)`).run();
  } catch (err) {
    console.error("Auto-migration of KDrama_blocks failed:", err);
  }
}
__name(checkAndMigrateBlocksTable, "checkAndMigrateBlocksTable");
async function handleDashboard(request, env2, ctx, user) {
  try {
    const dbUser = await env2.DB.prepare(`
      SELECT 
        u.*,
        b.badge_char AS premiumBadgeChar,
        e.emoji_char AS profileEmojiChar,
        e.animation_type AS profileEmojiAnim,
        (SELECT COUNT(*) FROM KDrama_followers WHERE Usernames = u.Usernames) AS followersCount,
        (SELECT COUNT(*) FROM KDrama_following WHERE Usernames = u.Usernames) AS followingCount,
        (SELECT COUNT(*) FROM KDrama_posts WHERE Usernames = u.Usernames) AS postsCount
      FROM KDrama_users u
      LEFT JOIN KDrama_premium_badges b ON u.premium_badge = b.badge_id
      LEFT JOIN KDrama_profile_emojis e ON u.profile_emoji = e.emoji_id
      WHERE u.uid = ?
    `).bind(user.uid).first();
    if (!dbUser) {
      return jsonResponse({ error: "User not found" }, 404);
    }
    const lastRefresh = dbUser.last_weekly_refresh;
    if (dbUser.role === "free" && lastRefresh) {
      const now = Date.now();
      const weekMs = 7 * 24 * 60 * 60 * 1e3;
      const msDiff = now - lastRefresh;
      if (msDiff >= weekMs) {
        const weeksElapsed = Math.floor(msDiff / weekMs);
        const newLastRefresh = lastRefresh + weeksElapsed * weekMs;
        const newCredits = (dbUser.credits_remaining || 0) + weeksElapsed;
        await env2.DB.prepare("UPDATE KDrama_users SET credits_remaining = ?, last_weekly_refresh = ?, updated_at = CURRENT_TIMESTAMP WHERE uid = ?").bind(newCredits, newLastRefresh, user.uid).run();
        dbUser.credits_remaining = newCredits;
        dbUser.last_weekly_refresh = newLastRefresh;
      }
    }
    const unlockedTitles = await env2.DB.prepare("SELECT titleId FROM KDrama_unlocked_titles WHERE uid = ?").bind(user.uid).all();
    const unlockedTitleIds = (unlockedTitles.results || []).map((r) => r.titleId);
    return jsonResponse({
      role: dbUser.role || "free",
      creditsRemaining: dbUser.credits_remaining ?? 10,
      creditsConsumed: dbUser.credits_consumed ?? 0,
      unlockedTitlesCount: unlockedTitleIds.length,
      nextRefreshSeconds: calculateNextRefreshSeconds(dbUser.last_weekly_refresh),
      unlockedTitleIds,
      username: dbUser.Usernames,
      displayName: dbUser.Display_name || "",
      profilePicUrl: dbUser.profile_picture || "",
      bio: dbUser.bio || "",
      isSupporter: dbUser.is_supporter === 1 || dbUser.role === "premium",
      premiumBadge: dbUser.premium_badge || "none",
      premiumBadgeChar: dbUser.premiumBadgeChar || "",
      profileEmoji: dbUser.profile_emoji || "none",
      profileEmojiChar: dbUser.profileEmojiChar || "",
      profileEmojiAnim: dbUser.profileEmojiAnim || "none",
      isPremium: dbUser.is_premium === 1 || dbUser.role === "premium",
      followersCount: dbUser.followersCount || 0,
      followingCount: dbUser.followingCount || 0,
      postsCount: dbUser.postsCount || 0
    });
  } catch (error) {
    console.error("Dashboard error:", error);
    return jsonResponse({ error: "Failed to load dashboard" }, 500);
  }
}
__name(handleDashboard, "handleDashboard");
function calculateNextRefreshSeconds(lastWeeklyRefresh) {
  if (!lastWeeklyRefresh) return 0;
  const nextRefresh = Number(lastWeeklyRefresh) + 7 * 24 * 60 * 60 * 1e3;
  return Math.max(0, Math.floor((nextRefresh - Date.now()) / 1e3));
}
__name(calculateNextRefreshSeconds, "calculateNextRefreshSeconds");
async function handleProfileUpdate(request, env2, ctx, user) {
  try {
    const { displayName, bio, profilePicUrl, username, premiumBadge, profileEmoji } = await request.json();
    const currentUser = await env2.DB.prepare("SELECT Usernames FROM KDrama_users WHERE uid = ?").bind(user.uid).first();
    if (!currentUser) {
      return jsonResponse({ error: "User not found" }, 404);
    }
    let targetUsername = currentUser.Usernames;
    if (username && username !== currentUser.Usernames) {
      const usernameExists = await env2.DB.prepare("SELECT Usernames FROM KDrama_users WHERE Usernames = ?").bind(username).first();
      if (usernameExists) {
        return jsonResponse({ error: "Username already taken" }, 409);
      }
      targetUsername = username;
    }
    await env2.DB.prepare(`
      UPDATE KDrama_users
      SET Usernames = ?, Display_name = ?, bio = ?, profile_picture = ?, premium_badge = ?, profile_emoji = ?, updated_at = CURRENT_TIMESTAMP
      WHERE uid = ?
    `).bind(targetUsername, displayName ?? null, bio ?? null, profilePicUrl ?? null, premiumBadge ?? null, profileEmoji ?? null, user.uid).run();
    return jsonResponse({ success: true, message: "Profile updated successfully", username: targetUsername });
  } catch (error) {
    console.error("Profile update error:", error);
    return jsonResponse({ error: "Failed to update profile" }, 500);
  }
}
__name(handleProfileUpdate, "handleProfileUpdate");
async function handleRegister(request, env2, ctx, user) {
  try {
    const { uid, email, username, displayName, profilePicUrl, bio } = await request.json();
    if (uid !== user.uid) {
      return jsonResponse({ error: "Unauthorized registration" }, 403);
    }
    const existing = await env2.DB.prepare("SELECT Usernames FROM KDrama_users WHERE Usernames = ? OR uid = ?").bind(username, uid).first();
    if (existing) {
      return jsonResponse({ error: "Username or account already registered" }, 409);
    }
    await env2.DB.prepare(`
      INSERT INTO KDrama_users (Usernames, uid, Display_name, profile_picture, bio, last_weekly_refresh)
      VALUES (?, ?, ?, ?, ?, ?)
    `).bind(username, uid, displayName || "", profilePicUrl || "", bio || "", Date.now()).run();
    return jsonResponse({ success: true, message: "User registered successfully" });
  } catch (error) {
    console.error("Registration error:", error);
    return jsonResponse({ error: "Failed to register user" }, 500);
  }
}
__name(handleRegister, "handleRegister");
async function handleCheckUsername(request, env2, ctx) {
  try {
    const url = new URL(request.url);
    const username = url.searchParams.get("username") || "";
    if (!username) {
      return jsonResponse({ available: false, error: "Username parameter missing" }, 400);
    }
    const existing = await env2.DB.prepare("SELECT Usernames FROM KDrama_users WHERE Usernames = ?").bind(username).first();
    return jsonResponse({ available: !existing });
  } catch (error) {
    console.error("Check username error:", error);
    return jsonResponse({ available: false, error: "Database error" }, 500);
  }
}
__name(handleCheckUsername, "handleCheckUsername");
async function handleLookupEmail(request, env2, ctx) {
  try {
    const url = new URL(request.url);
    const username = url.searchParams.get("username") || "";
    if (!username) {
      return jsonResponse({ error: "Username parameter missing" }, 400);
    }
    return jsonResponse({ email: `${username}@gmail.com` });
  } catch (error) {
    console.error("Lookup email error:", error);
    return jsonResponse({ error: "Lookup failed" }, 500);
  }
}
__name(handleLookupEmail, "handleLookupEmail");
async function handleWatchHistorySync(request, env2, ctx, user) {
  try {
    const { localHistory } = await request.json();
    const list = Array.isArray(localHistory) ? localHistory : [];
    const row = await env2.DB.prepare("SELECT watch_history FROM KDrama_users WHERE uid = ?").bind(user.uid).first();
    let dbHistory = [];
    if (row && row.watch_history) {
      try {
        dbHistory = JSON.parse(row.watch_history);
      } catch (_) {
      }
    }
    if (!Array.isArray(dbHistory)) dbHistory = [];
    const map = /* @__PURE__ */ new Map();
    dbHistory.forEach((item) => {
      const key = item && (item.parentId || item.id);
      if (key) map.set(key, item);
    });
    list.forEach((item) => {
      const key = item && (item.parentId || item.id);
      if (key) map.set(key, item);
    });
    const merged = Array.from(map.values());
    await env2.DB.prepare("UPDATE KDrama_users SET watch_history = ? WHERE uid = ?").bind(JSON.stringify(merged), user.uid).run();
    return jsonResponse({ success: true, watchHistory: merged });
  } catch (error) {
    console.error("Watch history sync error:", error);
    return jsonResponse({ error: "Sync failed" }, 500);
  }
}
__name(handleWatchHistorySync, "handleWatchHistorySync");
async function handleBookmarksSync(request, env2, ctx, user) {
  try {
    const { localBookmarks } = await request.json();
    const list = Array.isArray(localBookmarks) ? localBookmarks : [];
    const row = await env2.DB.prepare("SELECT bookmarks FROM KDrama_users WHERE uid = ?").bind(user.uid).first();
    let dbBookmarks = [];
    if (row && row.bookmarks) {
      try {
        dbBookmarks = JSON.parse(row.bookmarks);
      } catch (_) {
      }
    }
    if (!Array.isArray(dbBookmarks)) dbBookmarks = [];
    const map = /* @__PURE__ */ new Map();
    dbBookmarks.forEach((item) => {
      if (item && item.id) map.set(item.id, item);
    });
    list.forEach((item) => {
      if (item && item.id) map.set(item.id, item);
    });
    const merged = Array.from(map.values());
    await env2.DB.prepare("UPDATE KDrama_users SET bookmarks = ? WHERE uid = ?").bind(JSON.stringify(merged), user.uid).run();
    return jsonResponse({ success: true, bookmarks: merged });
  } catch (error) {
    console.error("Bookmarks sync error:", error);
    return jsonResponse({ error: "Sync failed" }, 500);
  }
}
__name(handleBookmarksSync, "handleBookmarksSync");
async function handleProfileOptions(request, env2, ctx, user) {
  try {
    const badges = await env2.DB.prepare("SELECT badge_id AS id, badge_char AS character, badge_label AS label FROM KDrama_premium_badges").all();
    const emojis = await env2.DB.prepare("SELECT emoji_id AS id, emoji_char AS character, emoji_label AS label, animation_type AS animationType FROM KDrama_profile_emojis").all();
    return jsonResponse({
      badges: badges.results || [],
      emojis: emojis.results || []
    });
  } catch (error) {
    console.error("Profile options error:", error);
    return jsonResponse({ error: "Failed to load profile options" }, 500);
  }
}
__name(handleProfileOptions, "handleProfileOptions");
async function handleUnlockHistory(request, env2, ctx, user) {
  try {
    const history = await env2.DB.prepare("SELECT titleId, titleName, tvType, poster_url, unlockedAt FROM KDrama_unlocked_titles WHERE uid = ? ORDER BY unlockedAt DESC").bind(user.uid).all();
    return jsonResponse({
      success: true,
      history: history.results || []
    });
  } catch (error) {
    console.error("Unlock history error:", error);
    return jsonResponse({ error: "Failed to load unlock history" }, 500);
  }
}
__name(handleUnlockHistory, "handleUnlockHistory");
async function handleUserSearch(request, env2, ctx, user) {
  try {
    const url = new URL(request.url);
    const query = url.searchParams.get("query") || "";
    if (!query) {
      return jsonResponse({ success: true, users: [] });
    }
    const currentUserRow = await env2.DB.prepare("SELECT Usernames FROM KDrama_users WHERE uid = ?").bind(user.uid).first();
    if (!currentUserRow) {
      return jsonResponse({ error: "User profile not registered" }, 404);
    }
    const currentUser = currentUserRow.Usernames;
    const searchTerm = `%${query}%`;
    const { results } = await env2.DB.prepare(`
      SELECT 
        u.Usernames AS username, 
        u.Display_name AS displayName, 
        u.profile_picture AS profilePicUrl, 
        u.bio,
        CASE WHEN EXISTS (
          SELECT 1 FROM KDrama_following f 
          WHERE f.Usernames = ? AND f.following_username = u.Usernames
        ) THEN 1 ELSE 0 END AS isFollowingByMe
      FROM KDrama_users u
      WHERE (u.Usernames LIKE ? OR u.Display_name LIKE ?) AND u.Usernames != ?
      LIMIT 30
    `).bind(currentUser, searchTerm, searchTerm, currentUser).all();
    const users = (results || []).map((r) => ({
      ...r,
      isFollowingByMe: r.isFollowingByMe === 1
    }));
    return jsonResponse({ success: true, users });
  } catch (error) {
    console.error("User search failure:", error);
    return jsonResponse({ error: "Failed to search users" }, 500);
  }
}
__name(handleUserSearch, "handleUserSearch");
async function handleUserInfo(request, env2, ctx, user) {
  try {
    const url = new URL(request.url);
    const targetUsername = url.searchParams.get("username") || "";
    let dbUser;
    if (targetUsername) {
      dbUser = await env2.DB.prepare(`
        SELECT 
          u.*,
          b.badge_char AS premiumBadgeChar,
          e.emoji_char AS profileEmojiChar,
          e.animation_type AS profileEmojiAnim,
          (SELECT COUNT(*) FROM KDrama_followers WHERE Usernames = u.Usernames) AS followersCount,
          (SELECT COUNT(*) FROM KDrama_following WHERE Usernames = u.Usernames) AS followingCount,
          (SELECT COUNT(*) FROM KDrama_posts WHERE Usernames = u.Usernames) AS postsCount
        FROM KDrama_users u
        LEFT JOIN KDrama_premium_badges b ON u.premium_badge = b.badge_id
        LEFT JOIN KDrama_profile_emojis e ON u.profile_emoji = e.emoji_id
        WHERE u.Usernames = ?
      `).bind(targetUsername).first();
    } else {
      dbUser = await env2.DB.prepare(`
        SELECT 
          u.*,
          b.badge_char AS premiumBadgeChar,
          e.emoji_char AS profileEmojiChar,
          e.animation_type AS profileEmojiAnim,
          (SELECT COUNT(*) FROM KDrama_followers WHERE Usernames = u.Usernames) AS followersCount,
          (SELECT COUNT(*) FROM KDrama_following WHERE Usernames = u.Usernames) AS followingCount,
          (SELECT COUNT(*) FROM KDrama_posts WHERE Usernames = u.Usernames) AS postsCount
        FROM KDrama_users u
        LEFT JOIN KDrama_premium_badges b ON u.premium_badge = b.badge_id
        LEFT JOIN KDrama_profile_emojis e ON u.profile_emoji = e.emoji_id
        WHERE u.uid = ?
      `).bind(user.uid).first();
    }
    if (!dbUser) {
      return jsonResponse({ error: "User not found" }, 404);
    }
    const currentUserRow = await env2.DB.prepare("SELECT Usernames FROM KDrama_users WHERE uid = ?").bind(user.uid).first();
    const currentUser = currentUserRow ? currentUserRow.Usernames : "";
    await checkAndMigrateBlocksTable(env2.DB);
    const isFollowingByMe = await env2.DB.prepare("SELECT 1 FROM KDrama_following WHERE Usernames = ? AND following_username = ?").bind(currentUser, dbUser.Usernames).first();
    const isBlockedByMe = await env2.DB.prepare("SELECT 1 FROM KDrama_blocks WHERE blocker_username = ? AND blocked_username = ?").bind(currentUser, dbUser.Usernames).first();
    const hasBlockedMe = await env2.DB.prepare("SELECT 1 FROM KDrama_blocks WHERE blocker_username = ? AND blocked_username = ?").bind(dbUser.Usernames, currentUser).first();
    return jsonResponse({
      role: dbUser.role || "free",
      username: dbUser.Usernames,
      displayName: dbUser.Display_name || "",
      profilePicUrl: dbUser.profile_picture || "",
      bio: dbUser.bio || "",
      isSupporter: dbUser.is_supporter === 1 || dbUser.role === "premium",
      premiumBadge: dbUser.premium_badge || "none",
      premiumBadgeChar: dbUser.premiumBadgeChar || "",
      profileEmoji: dbUser.profile_emoji || "none",
      profileEmojiChar: dbUser.profileEmojiChar || "",
      profileEmojiAnim: dbUser.profileEmojiAnim || "none",
      isPremium: dbUser.is_premium === 1 || dbUser.role === "premium",
      followersCount: dbUser.followersCount || 0,
      followingCount: dbUser.followingCount || 0,
      postsCount: dbUser.postsCount || 0,
      isFollowingByMe: !!isFollowingByMe,
      isBlockedByMe: !!isBlockedByMe,
      hasBlockedMe: !!hasBlockedMe
    });
  } catch (error) {
    console.error("User info error:", error);
    return jsonResponse({ error: "Failed to load user info" }, 500);
  }
}
__name(handleUserInfo, "handleUserInfo");
async function handleBlockToggle(request, env2, ctx, user) {
  try {
    const { targetUsername } = await request.json();
    if (!targetUsername) {
      return jsonResponse({ error: "Missing targetUsername" }, 400);
    }
    await checkAndMigrateBlocksTable(env2.DB);
    const currentUserRow = await env2.DB.prepare("SELECT Usernames FROM KDrama_users WHERE uid = ?").bind(user.uid).first();
    if (!currentUserRow) {
      return jsonResponse({ error: "User profile not registered" }, 404);
    }
    const blocker = currentUserRow.Usernames;
    if (blocker.toLowerCase() === targetUsername.toLowerCase()) {
      return jsonResponse({ error: "You cannot block yourself" }, 400);
    }
    const lowerTarget = targetUsername.toLowerCase();
    if (lowerTarget === "korean_insta_officials" || lowerTarget === "korean_insta_worker" || lowerTarget.includes("official") || lowerTarget.includes("worker") || lowerTarget === "admin") {
      return jsonResponse({ error: "This official app account cannot be blocked." }, 400);
    }
    const existing = await env2.DB.prepare("SELECT 1 FROM KDrama_blocks WHERE LOWER(blocker_username) = LOWER(?) AND LOWER(blocked_username) = LOWER(?)").bind(blocker, targetUsername).first();
    if (existing) {
      await env2.DB.prepare("DELETE FROM KDrama_blocks WHERE LOWER(blocker_username) = LOWER(?) AND LOWER(blocked_username) = LOWER(?)").bind(blocker, targetUsername).run();
      return jsonResponse({ success: true, blocked: false, message: "User unblocked successfully" });
    } else {
      await env2.DB.prepare("INSERT INTO KDrama_blocks (blocker_username, blocked_username) VALUES (?, ?)").bind(blocker, targetUsername).run();
      await env2.DB.prepare("DELETE FROM KDrama_followers WHERE LOWER(Usernames) = LOWER(?) AND LOWER(follower_username) = LOWER(?)").bind(targetUsername, blocker).run();
      await env2.DB.prepare("DELETE FROM KDrama_following WHERE LOWER(Usernames) = LOWER(?) AND LOWER(following_username) = LOWER(?)").bind(blocker, targetUsername).run();
      await env2.DB.prepare("DELETE FROM KDrama_followers WHERE LOWER(Usernames) = LOWER(?) AND LOWER(follower_username) = LOWER(?)").bind(blocker, targetUsername).run();
      await env2.DB.prepare("DELETE FROM KDrama_following WHERE LOWER(Usernames) = LOWER(?) AND LOWER(following_username) = LOWER(?)").bind(targetUsername, blocker).run();
      return jsonResponse({ success: true, blocked: true, message: "User blocked successfully" });
    }
  } catch (error) {
    console.error("Block toggle error:", error);
    return jsonResponse({ error: "Failed to toggle block status" }, 500);
  }
}
__name(handleBlockToggle, "handleBlockToggle");

// src/handlers/title.js
init_virtual_unenv_global_polyfill_cloudflare_unenv_preset_node_process();
init_performance2();
async function handleTitleUnlock(request, env2, ctx, user) {
  try {
    const { titleId, titleName, tvType, posterUrl } = await request.json();
    const numericTitleId = Number(titleId);
    const alreadyUnlocked = await env2.DB.prepare("SELECT 1 FROM KDrama_unlocked_titles WHERE uid = ? AND titleId = ?").bind(user.uid, numericTitleId).first();
    if (alreadyUnlocked) {
      return jsonResponse({ success: true, message: "Title already unlocked" });
    }
    const dbUser = await env2.DB.prepare("SELECT role, is_premium, credits_remaining, credits_consumed FROM KDrama_users WHERE uid = ?").bind(user.uid).first();
    if (!dbUser) {
      return jsonResponse({ error: "User profile not registered" }, 404);
    }
    if (dbUser.is_premium === 1 || dbUser.role === "premium") {
      await env2.DB.prepare("INSERT OR IGNORE INTO KDrama_unlocked_titles (uid, titleId, titleName, tvType, poster_url) VALUES (?, ?, ?, ?, ?)").bind(user.uid, numericTitleId, titleName || "", tvType || "", posterUrl || "").run();
      return jsonResponse({
        success: true,
        message: "Title unlocked successfully via Premium Tier",
        creditsRemaining: dbUser.credits_remaining
      });
    }
    if (dbUser.credits_remaining <= 0) {
      return jsonResponse({ success: false, error: "Insufficient credits. Upgrade to Premium." }, 403);
    }
    const remaining = dbUser.credits_remaining - 1;
    const consumed = dbUser.credits_consumed + 1;
    await env2.DB.batch([
      env2.DB.prepare(`
        UPDATE KDrama_users
        SET credits_remaining = ?, credits_consumed = ?, updated_at = CURRENT_TIMESTAMP
        WHERE uid = ?
      `).bind(remaining, consumed, user.uid),
      env2.DB.prepare(`
        INSERT OR IGNORE INTO KDrama_unlocked_titles (uid, titleId, titleName, tvType, poster_url)
        VALUES (?, ?, ?, ?, ?)
      `).bind(user.uid, numericTitleId, titleName || "", tvType || "", posterUrl || "")
    ]);
    return jsonResponse({
      success: true,
      message: "Title unlocked successfully",
      creditsRemaining: remaining
    });
  } catch (error) {
    console.error("Title unlock failure:", error);
    return jsonResponse({ error: "Failed to unlock title" }, 500);
  }
}
__name(handleTitleUnlock, "handleTitleUnlock");
async function handleDownloadValidate(request, env2, ctx, user) {
  try {
    const { episodeId } = await request.json();
    const dbUser = await env2.DB.prepare("SELECT role, is_premium, credits_remaining FROM KDrama_users WHERE uid = ?").bind(user.uid).first();
    if (!dbUser) {
      return jsonResponse({ allowed: false, error: "User profile not registered" }, 404);
    }
    if (dbUser.is_premium === 1 || dbUser.role === "premium") {
      const todayStr = (/* @__PURE__ */ new Date()).toISOString().split("T")[0];
      const record = await env2.DB.prepare("SELECT download_count FROM KDrama_downloads WHERE uid = ? AND download_date = ?").bind(user.uid, todayStr).first();
      if (record) {
        const count = record.download_count || 0;
        if (count >= 15) {
          return jsonResponse({ allowed: false, error: "Daily download limit of 15 exceeded", remainingDownloads: 0 });
        }
        await env2.DB.prepare("UPDATE KDrama_downloads SET download_count = download_count + 1 WHERE uid = ? AND download_date = ?").bind(user.uid, todayStr).run();
        return jsonResponse({ allowed: true, limitType: "premium", remainingDownloads: 15 - (count + 1) });
      } else {
        await env2.DB.prepare("INSERT INTO KDrama_downloads (uid, download_date, download_count) VALUES (?, ?, 1)").bind(user.uid, todayStr).run();
        return jsonResponse({ allowed: true, limitType: "premium", remainingDownloads: 14 });
      }
    }
    if (dbUser.credits_remaining <= 0) {
      return jsonResponse({ allowed: false, error: "Insufficient credits for download" });
    }
    return jsonResponse({ allowed: true, limitType: "free", remainingDownloads: dbUser.credits_remaining });
  } catch (error) {
    console.error("Download validation failure:", error);
    return jsonResponse({ allowed: false, error: "Failed to validate download limit" }, 500);
  }
}
__name(handleDownloadValidate, "handleDownloadValidate");

// src/handlers/payment.js
init_virtual_unenv_global_polyfill_cloudflare_unenv_preset_node_process();
init_performance2();
async function handlePaymentCheckout(request, env2, ctx) {
  const url = new URL(request.url);
  const firebaseUid = url.searchParams.get("uid");
  const email = url.searchParams.get("email") || "";
  if (!firebaseUid) {
    return new Response("Missing UID", { status: 400 });
  }
  const checkoutHtml = getRazorpayCheckoutHtml(firebaseUid, email, env2);
  return new Response(checkoutHtml, {
    status: 200,
    headers: { "Content-Type": "text/html" }
  });
}
__name(handlePaymentCheckout, "handlePaymentCheckout");
async function handlePaymentCallback(request, env2, ctx) {
  if (request.method !== "POST") {
    return new Response("Method not allowed", { status: 405 });
  }
  const formData = await request.formData();
  const razorpayPaymentId = formData.get("razorpay_payment_id");
  const uid = formData.get("uid");
  if (!razorpayPaymentId || !uid) {
    return new Response("Payment verification failed. Missing fields.", { status: 400 });
  }
  try {
    await env2.DB.prepare(`
      UPDATE KDrama_users
      SET is_premium = 1, role = 'premium', premium_badge = 'gold_crown', updated_at = CURRENT_TIMESTAMP
      WHERE uid = ?
    `).bind(uid).run();
    console.log("Payment callback successfully upgraded user to premium in D1:", uid);
  } catch (dbErr) {
    console.error("Failed to upgrade user to premium in D1 during payment callback:", dbErr.message);
    return new Response("Payment recorded, but database upgrade failed.", { status: 500 });
  }
  const successHtml = `
    <!DOCTYPE html>
    <html>
    <head>
      <title>Payment Successful</title>
      <meta name="viewport" content="width=device-width, initial-scale=1.0">
      <style>
        body { font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, Helvetica, Arial, sans-serif; background-color: #121212; color: #ffffff; text-align: center; padding: 50px 20px; }
        .card { background-color: #1e1e1e; border-radius: 12px; padding: 30px; box-shadow: 0 4px 15px rgba(0,0,0,0.5); max-width: 400px; margin: 0 auto; }
        .success-icon { font-size: 64px; color: #4caf50; margin-bottom: 20px; }
        h1 { margin-top: 0; font-size: 24px; color: #ffffff; }
        p { color: #aaaaaa; line-height: 1.5; margin-bottom: 30px; }
        .btn { background: linear-gradient(135deg, #6c5ce7, #a8a5e6); color: white; padding: 12px 24px; border: none; border-radius: 6px; font-weight: bold; text-decoration: none; cursor: pointer; display: inline-block; }
      </style>
    </head>
    <body>
      <div class="card">
        <div class="success-icon">\u2713</div>
        <h1>Upgrade Successful!</h1>
        <p>Thank you for subscribing to premium! Your account is now upgraded to Premium. Please return to the app.</p>
        <button class="btn" onclick="if(window.Android){window.Android.onPaymentSuccess();}else{window.close();}">Return to App</button>
      </div>
    </body>
    </html>
  `;
  return new Response(successHtml, {
    status: 200,
    headers: { "Content-Type": "text/html" }
  });
}
__name(handlePaymentCallback, "handlePaymentCallback");

// src/handlers/upload.js
init_virtual_unenv_global_polyfill_cloudflare_unenv_preset_node_process();
init_performance2();

// src/utils/vidara.js
init_virtual_unenv_global_polyfill_cloudflare_unenv_preset_node_process();
init_performance2();
var BASE_URL = "https://vidaraa.cc";
async function fetchJson(endpoint, params = {}) {
  const url = new URL(`${BASE_URL}${endpoint}`);
  Object.entries(params).forEach(([key, val]) => {
    if (val !== void 0 && val !== null && val !== "") {
      url.searchParams.append(key, String(val));
    }
  });
  const response = await fetch(url.toString(), {
    method: "GET",
    headers: {
      "Accept": "application/json"
    }
  });
  if (!response.ok) {
    throw new Error(`Vidara API HTTP error: ${response.status} ${response.statusText}`);
  }
  const data = await response.json();
  if (data && data.status !== 200) {
    throw new Error(`Vidara API error: ${data.msg || "Unknown error"}`);
  }
  return data;
}
__name(fetchJson, "fetchJson");
async function getUploadServer(apiKey) {
  return fetchJson("/api/upload/server", { key: apiKey });
}
__name(getUploadServer, "getUploadServer");

// src/utils/goodstream.js
init_virtual_unenv_global_polyfill_cloudflare_unenv_preset_node_process();
init_performance2();
var BASE_URL2 = "https://goodstream.one";
async function fetchJson2(endpoint, params = {}) {
  const url = new URL(`${BASE_URL2}${endpoint}`);
  Object.entries(params).forEach(([key, val]) => {
    if (val !== void 0 && val !== null && val !== "") {
      url.searchParams.append(key, String(val));
    }
  });
  const response = await fetch(url.toString(), {
    method: "GET",
    headers: {
      "Accept": "application/json"
    }
  });
  if (!response.ok) {
    throw new Error(`GoodStream API HTTP error: ${response.status} ${response.statusText}`);
  }
  const data = await response.json();
  if (data && data.status !== 200) {
    throw new Error(`GoodStream API error: ${data.msg || "Unknown error"}`);
  }
  return data;
}
__name(fetchJson2, "fetchJson");
async function getUploadServer2(apiKey) {
  return fetchJson2("/api/upload/server", { key: apiKey });
}
__name(getUploadServer2, "getUploadServer");

// src/handlers/upload.js
var TRANSIENT_SIGNING_SECRET = "seoul_transient_signing_secret_key_123456";
async function generateUploadToken(username, mediaId, quality, expiry) {
  const message = `${username}:${mediaId}:${quality}:${expiry}`;
  const encoder = new TextEncoder();
  const key = await crypto.subtle.importKey(
    "raw",
    encoder.encode(TRANSIENT_SIGNING_SECRET),
    { name: "HMAC", hash: "SHA-256" },
    false,
    ["sign"]
  );
  const signatureBuffer = await crypto.subtle.sign("HMAC", key, encoder.encode(message));
  const signature = Array.from(new Uint8Array(signatureBuffer)).map((b) => b.toString(16).padStart(2, "0")).join("");
  return `${message}.${signature}`;
}
__name(generateUploadToken, "generateUploadToken");
async function verifyUploadToken(token) {
  if (!token) return null;
  const parts = token.split(".");
  if (parts.length !== 2) return null;
  const [message, signature] = parts;
  const [username, mediaId, quality, expiryStr] = message.split(":");
  const expiry = parseInt(expiryStr, 10);
  if (Date.now() > expiry) return null;
  const encoder = new TextEncoder();
  const key = await crypto.subtle.importKey(
    "raw",
    encoder.encode(TRANSIENT_SIGNING_SECRET),
    { name: "HMAC", hash: "SHA-256" },
    false,
    ["verify"]
  );
  const sigBytes = new Uint8Array(signature.match(/.{1,2}/g).map((byte) => parseInt(byte, 16)));
  const isValid = await crypto.subtle.verify("HMAC", key, sigBytes, encoder.encode(message));
  if (!isValid) return null;
  return { username, mediaId, quality };
}
__name(verifyUploadToken, "verifyUploadToken");
async function handleImageUpload(request, env2, ctx) {
  try {
    const url = new URL(request.url);
    const formData = await request.formData();
    const file = formData.get("file");
    if (!file) {
      return jsonResponse({ error: "No file uploaded" }, 400);
    }
    let uploadSuccess = false;
    let imageUrl = "";
    const isVideo = file.type && (file.type.startsWith("video") || file.type.startsWith("audio")) || file.name && (file.name.endsWith(".mp4") || file.name.endsWith(".ts") || file.name.endsWith(".mp3") || file.name.endsWith(".m4a") || file.name.endsWith(".wav"));
    if (isVideo) {
      if (env2.VIDARA_API_KEY && !env2.VIDARA_API_KEY.includes("mock")) {
        try {
          console.log("Uploading video to Vidara...");
          const serverRes = await fetch(`https://vidaraa.cc/api/upload/server?key=${env2.VIDARA_API_KEY}`);
          if (serverRes.ok) {
            const serverData = await serverRes.json();
            if (serverData && serverData.result) {
              const uploadUrl = serverData.result;
              const uploadFormData = new FormData();
              uploadFormData.append("file", file);
              const uploadRes = await fetch(`${uploadUrl}/01?key=${env2.VIDARA_API_KEY}`, {
                method: "POST",
                body: uploadFormData
              });
              if (uploadRes.ok) {
                const uploadData = await uploadRes.json();
                if (uploadData && uploadData.result && uploadData.result[0]) {
                  const fileCode = uploadData.result[0].filecode;
                  imageUrl = `https://vidaraa.cc/e/${fileCode}`;
                  uploadSuccess = true;
                  console.log("Vidara upload successful:", imageUrl);
                }
              }
            }
          }
        } catch (err) {
          console.error("Vidara upload failed:", err.message);
        }
      }
      if (!uploadSuccess && env2.GOODSTREAM_API_KEY && !env2.GOODSTREAM_API_KEY.includes("mock")) {
        try {
          console.log("Uploading video to GoodStream...");
          const serverRes = await fetch(`https://goodstream.one/api/upload/server?key=${env2.GOODSTREAM_API_KEY}`);
          if (serverRes.ok) {
            const serverData = await serverRes.json();
            if (serverData && serverData.result) {
              const uploadUrl = serverData.result;
              const uploadFormData = new FormData();
              uploadFormData.append("file", file);
              const uploadRes = await fetch(`${uploadUrl}/01?key=${env2.GOODSTREAM_API_KEY}`, {
                method: "POST",
                body: uploadFormData
              });
              if (uploadRes.ok) {
                const uploadData = await uploadRes.json();
                if (uploadData && uploadData.result && uploadData.result[0]) {
                  const fileCode = uploadData.result[0].filecode;
                  imageUrl = `https://goodstream.one/e/${fileCode}`;
                  uploadSuccess = true;
                  console.log("GoodStream upload successful:", imageUrl);
                }
              }
            }
          }
        } catch (err) {
          console.error("GoodStream upload failed:", err.message);
        }
      }
    }
    if (!uploadSuccess) {
      const cloudName = env2.CLOUDINARY_CLOUD_NAME;
      const apiKey = env2.CLOUDINARY_API_KEY;
      const apiSecret = env2.CLOUDINARY_API_SECRET;
      if (cloudName && apiKey && apiSecret) {
        try {
          let username = url.searchParams.get("username");
          const isProfilePic = !!username;
          if (!username) {
            const authHeader = request.headers.get("Authorization");
            if (authHeader && authHeader.startsWith("Bearer ")) {
              const token = authHeader.substring(7);
              const { verifyFirebaseToken: verifyFirebaseToken2 } = await Promise.resolve().then(() => (init_crypto(), crypto_exports));
              const payload = await verifyFirebaseToken2(token, env2);
              if (payload && payload.uid) {
                const userRow = await env2.DB.prepare("SELECT Usernames FROM KDrama_users WHERE uid = ?").bind(payload.uid).first();
                if (userRow) {
                  username = userRow.Usernames;
                }
              }
            }
          }
          if (!username) {
            username = "default_user";
          }
          const formattedDate = (/* @__PURE__ */ new Date()).toISOString().slice(0, 10).replace(/-/g, "");
          const folder = isProfilePic ? `${username}/profile_pic` : `${username}/post`;
          const publicId = isProfilePic ? "profile_pic" : `post_${Date.now()}_${formattedDate}`;
          const timestamp = Math.floor(Date.now() / 1e3).toString();
          const paramsMap = /* @__PURE__ */ new Map();
          paramsMap.set("folder", folder);
          paramsMap.set("public_id", publicId);
          paramsMap.set("timestamp", timestamp);
          if (isProfilePic) {
            paramsMap.set("overwrite", "true");
            paramsMap.set("invalidate", "true");
          }
          const sortedKeys = Array.from(paramsMap.keys()).sort();
          const paramsToSign = sortedKeys.map((k) => `${k}=${paramsMap.get(k)}`).join("&");
          const signature = await generateSHA1Signature(paramsToSign, apiSecret);
          const cloudinaryFormData = new FormData();
          cloudinaryFormData.append("file", file);
          for (const [k, v] of paramsMap.entries()) {
            cloudinaryFormData.append(k, v);
          }
          cloudinaryFormData.append("api_key", apiKey);
          cloudinaryFormData.append("signature", signature);
          cloudinaryFormData.append("resource_type", "auto");
          const cloudinaryResponse = await fetch(`https://api.cloudinary.com/v1_1/${cloudName}/auto/upload`, {
            method: "POST",
            body: cloudinaryFormData
          });
          if (cloudinaryResponse.ok) {
            const result = await cloudinaryResponse.json();
            imageUrl = result.secure_url;
            uploadSuccess = true;
            console.log("Cloudinary upload successful:", imageUrl);
          } else {
            console.warn("Cloudinary returned error status. Falling back to R2.");
          }
        } catch (err) {
          console.error("Cloudinary failed:", err.message);
        }
      }
    }
    if (!uploadSuccess) {
      if (!env2.VIDEO_BUCKET) {
        return jsonResponse({ error: "Storage options unavailable" }, 500);
      }
      const uniqueId = crypto.randomUUID();
      const extension = file.name ? file.name.split(".").pop() : "jpg";
      const r2Key = `images/${uniqueId}.${extension}`;
      await env2.VIDEO_BUCKET.put(r2Key, file, {
        httpMetadata: { contentType: file.type || "image/jpeg" }
      });
      imageUrl = `${url.origin}/media/${r2Key}`;
    }
    return jsonResponse({ secure_url: imageUrl, fallback_used: !uploadSuccess });
  } catch (error) {
    console.error("Image upload exception:", error);
    return jsonResponse({ error: "Upload execution failure" }, 500);
  }
}
__name(handleImageUpload, "handleImageUpload");
async function handleGetVideoUploadTarget(request, env2, ctx, user) {
  try {
    const url = new URL(request.url);
    const type = url.searchParams.get("type") || "video";
    const dbUser = await env2.DB.prepare("SELECT is_premium, Usernames FROM KDrama_users WHERE uid = ?").bind(user.uid).first();
    if (!dbUser) {
      return jsonResponse({ error: "User not found" }, 404);
    }
    const isPremium = dbUser.is_premium === 1;
    if (isPremium) {
      const mediaId = crypto.randomUUID();
      const expiry = Date.now() + 15 * 60 * 1e3;
      const token1080 = await generateUploadToken(dbUser.Usernames, mediaId, "1080p", expiry);
      const token720 = await generateUploadToken(dbUser.Usernames, mediaId, "720p", expiry);
      const token480 = await generateUploadToken(dbUser.Usernames, mediaId, "480p", expiry);
      return jsonResponse({
        provider: "r2",
        mediaId,
        cappedSeconds: type === "reel" ? 90 : 60,
        urls: {
          "1080p": `${url.origin}/upload/r2-proxy?token=${encodeURIComponent(token1080)}`,
          "720p": `${url.origin}/upload/r2-proxy?token=${encodeURIComponent(token720)}`,
          "480p": `${url.origin}/upload/r2-proxy?token=${encodeURIComponent(token480)}`
        }
      });
    } else {
      const provider = url.searchParams.get("provider") || "goodstream";
      let uploadUrl = "";
      let apiKey = "";
      if (provider === "goodstream") {
        apiKey = env2.GOODSTREAM_API_KEY || "mock_gs_key";
        const gsRes = await getUploadServer2(apiKey);
        uploadUrl = gsRes.result;
      } else {
        apiKey = env2.VIDARA_API_KEY || "mock_vidara_key";
        const vidaraRes = await getUploadServer(apiKey);
        uploadUrl = vidaraRes.result;
      }
      return jsonResponse({
        provider,
        uploadUrl,
        apiKey
      });
    }
  } catch (error) {
    console.error("Get video upload target error:", error);
    return jsonResponse({ error: "Failed to allocate upload target" }, 500);
  }
}
__name(handleGetVideoUploadTarget, "handleGetVideoUploadTarget");
async function handleR2ProxyUpload(request, env2, ctx) {
  try {
    const url = new URL(request.url);
    const token = url.searchParams.get("token");
    const verified = await verifyUploadToken(token);
    if (!verified) {
      return jsonResponse({ error: "Invalid or expired upload token" }, 403);
    }
    if (request.method !== "PUT") {
      return jsonResponse({ error: "Method not allowed. Use PUT for binary upload." }, 405);
    }
    const { mediaId, quality } = verified;
    const key = `videos/${mediaId}/${quality}.mp4`;
    const contentType = request.headers.get("content-type") || "video/mp4";
    await env2.VIDEO_BUCKET.put(key, request.body, {
      httpMetadata: { contentType }
    });
    return jsonResponse({
      success: true,
      url: `${url.origin}/media/${key}`
    });
  } catch (error) {
    console.error("R2 proxy upload failure:", error);
    return jsonResponse({ error: "R2 proxy upload failed" }, 500);
  }
}
__name(handleR2ProxyUpload, "handleR2ProxyUpload");

// src/handlers/watchTogether.js
init_virtual_unenv_global_polyfill_cloudflare_unenv_preset_node_process();
init_performance2();
async function handleRoomCreate(request, env2, ctx, user) {
  try {
    const { mediaUrl, mediaTitle } = await request.json();
    if (!mediaUrl) {
      return jsonResponse({ error: "Missing mediaUrl" }, 400);
    }
    const currentUserRow = await env2.DB.prepare("SELECT Usernames FROM KDrama_users WHERE uid = ?").bind(user.uid).first();
    if (!currentUserRow) {
      return jsonResponse({ error: "User profile not registered" }, 404);
    }
    const currentUser = currentUserRow.Usernames;
    const roomId = Math.random().toString(36).substring(2, 8).toUpperCase();
    await env2.DB.batch([
      env2.DB.prepare(`
        INSERT INTO KDrama_watch_rooms (room_id, host_username, video_url, video_title, current_time_seconds, is_playing)
        VALUES (?, ?, ?, ?, 0.0, 0)
      `).bind(roomId, currentUser, mediaUrl, mediaTitle || "Untitled Media"),
      env2.DB.prepare(`
        INSERT INTO KDrama_watch_participants (room_id, username)
        VALUES (?, ?)
      `).bind(roomId, currentUser)
    ]);
    return jsonResponse({ success: true, roomId, hostUsername: currentUser });
  } catch (error) {
    console.error("Room create failure:", error);
    return jsonResponse({ error: "Failed to create watch room" }, 500);
  }
}
__name(handleRoomCreate, "handleRoomCreate");
async function handleRoomJoin(request, env2, ctx, user) {
  try {
    const { roomId } = await request.json();
    const currentUserRow = await env2.DB.prepare("SELECT Usernames FROM KDrama_users WHERE uid = ?").bind(user.uid).first();
    if (!currentUserRow) {
      return jsonResponse({ error: "User profile not registered" }, 404);
    }
    const currentUser = currentUserRow.Usernames;
    const room = await env2.DB.prepare("SELECT room_id FROM KDrama_watch_rooms WHERE room_id = ?").bind(roomId).first();
    if (!room) {
      return jsonResponse({ error: "Watch room not found" }, 404);
    }
    await env2.DB.prepare(`
      INSERT OR IGNORE INTO KDrama_watch_participants (room_id, username)
      VALUES (?, ?)
    `).bind(roomId, currentUser).run();
    return jsonResponse({ success: true, roomId });
  } catch (error) {
    console.error("Room join failure:", error);
    return jsonResponse({ error: "Failed to join watch room" }, 500);
  }
}
__name(handleRoomJoin, "handleRoomJoin");
async function handleSyncPlayback(request, env2, ctx, user) {
  try {
    const { roomId, currentTimeSeconds, isPlaying } = await request.json();
    const currentUserRow = await env2.DB.prepare("SELECT Usernames FROM KDrama_users WHERE uid = ?").bind(user.uid).first();
    if (!currentUserRow) {
      return jsonResponse({ error: "User profile not registered" }, 404);
    }
    const currentUser = currentUserRow.Usernames;
    const room = await env2.DB.prepare("SELECT host_username FROM KDrama_watch_rooms WHERE room_id = ?").bind(roomId).first();
    if (!room) {
      return jsonResponse({ error: "Watch room not found" }, 404);
    }
    if (room.host_username !== currentUser) {
      return jsonResponse({ error: "Only the host can sync playback state" }, 403);
    }
    await env2.DB.prepare(`
      UPDATE KDrama_watch_rooms
      SET current_time_seconds = ?, is_playing = ?, updated_at = CURRENT_TIMESTAMP
      WHERE room_id = ?
    `).bind(Number(currentTimeSeconds || 0), isPlaying ? 1 : 0, roomId).run();
    return jsonResponse({ success: true });
  } catch (error) {
    console.error("Room sync failure:", error);
    return jsonResponse({ error: "Failed to sync watch room" }, 500);
  }
}
__name(handleSyncPlayback, "handleSyncPlayback");
async function handleGetSyncState(request, env2, ctx, user) {
  try {
    const url = new URL(request.url);
    const roomId = url.searchParams.get("roomId");
    if (!roomId) {
      return jsonResponse({ error: "Missing roomId parameter" }, 400);
    }
    const currentUserRow = await env2.DB.prepare("SELECT Usernames FROM KDrama_users WHERE uid = ?").bind(user.uid).first();
    if (!currentUserRow) {
      return jsonResponse({ error: "User profile not registered" }, 404);
    }
    const currentUser = currentUserRow.Usernames;
    const isMember = await env2.DB.prepare("SELECT 1 FROM KDrama_watch_participants WHERE room_id = ? AND username = ?").bind(roomId, currentUser).first();
    if (!isMember) {
      return jsonResponse({ error: "Access denied. You are not a participant of this watch room." }, 403);
    }
    const room = await env2.DB.prepare("SELECT * FROM KDrama_watch_rooms WHERE room_id = ?").bind(roomId).first();
    if (!room) {
      return jsonResponse({ error: "Watch room not found" }, 404);
    }
    const { results: participants } = await env2.DB.prepare("SELECT username FROM KDrama_watch_participants WHERE room_id = ?").bind(roomId).all();
    return jsonResponse({
      success: true,
      roomId: room.room_id,
      hostUsername: room.host_username,
      videoUrl: room.video_url,
      videoTitle: room.video_title,
      currentTimeSeconds: room.current_time_seconds,
      isPlaying: room.is_playing === 1,
      updatedAt: room.updated_at,
      participants: (participants || []).map((p) => p.username)
    });
  } catch (error) {
    console.error("Get room state failure:", error);
    return jsonResponse({ error: "Failed to fetch room state" }, 500);
  }
}
__name(handleGetSyncState, "handleGetSyncState");

// src/handlers/followers.js
init_virtual_unenv_global_polyfill_cloudflare_unenv_preset_node_process();
init_performance2();
async function handleGetFollowers(request, env2, ctx, user) {
  try {
    const url = new URL(request.url);
    const targetUsername = url.searchParams.get("username");
    const currentUserRow = await env2.DB.prepare("SELECT Usernames FROM KDrama_users WHERE uid = ?").bind(user.uid).first();
    if (!currentUserRow) {
      return jsonResponse({ error: "User profile not registered" }, 404);
    }
    const currentUser = currentUserRow.Usernames;
    const searchUser = targetUsername || currentUser;
    const { results } = await env2.DB.prepare(`
      SELECT 
        u.Usernames AS username, 
        u.Display_name AS displayName, 
        u.profile_picture AS profilePicUrl, 
        u.bio,
        CASE WHEN EXISTS (
          SELECT 1 FROM KDrama_following f 
          WHERE f.Usernames = ? AND f.following_username = u.Usernames
        ) THEN 1 ELSE 0 END AS isFollowingByMe
      FROM KDrama_followers fw
      JOIN KDrama_users u ON fw.follower_username = u.Usernames
      WHERE fw.Usernames = ?
    `).bind(currentUser, searchUser).all();
    const followers = (results || []).map((r) => ({
      ...r,
      isFollowingByMe: r.isFollowingByMe === 1
    }));
    return jsonResponse({ success: true, followers });
  } catch (error) {
    console.error("Get followers failure:", error);
    return jsonResponse({ error: "Failed to fetch followers" }, 500);
  }
}
__name(handleGetFollowers, "handleGetFollowers");
async function handleFollowToggle(request, env2, ctx, user) {
  try {
    const { targetUsername } = await request.json();
    const currentUserRow = await env2.DB.prepare("SELECT Usernames FROM KDrama_users WHERE uid = ?").bind(user.uid).first();
    if (!currentUserRow) {
      return jsonResponse({ error: "User profile not registered" }, 404);
    }
    const currentUser = currentUserRow.Usernames;
    if (currentUser === targetUsername) {
      return jsonResponse({ error: "You cannot follow yourself" }, 400);
    }
    const targetExists = await env2.DB.prepare("SELECT Usernames FROM KDrama_users WHERE Usernames = ?").bind(targetUsername).first();
    if (!targetExists) {
      return jsonResponse({ error: "Target user not found" }, 404);
    }
    const existing = await env2.DB.prepare("SELECT 1 FROM KDrama_following WHERE Usernames = ? AND following_username = ?").bind(currentUser, targetUsername).first();
    const isFollowing = !!existing;
    if (isFollowing) {
      await env2.DB.batch([
        env2.DB.prepare("DELETE FROM KDrama_followers WHERE Usernames = ? AND follower_username = ?").bind(targetUsername, currentUser),
        env2.DB.prepare("DELETE FROM KDrama_following WHERE Usernames = ? AND following_username = ?").bind(currentUser, targetUsername)
      ]);
    } else {
      await env2.DB.batch([
        env2.DB.prepare("INSERT INTO KDrama_followers (Usernames, follower_username) VALUES (?, ?)").bind(targetUsername, currentUser),
        env2.DB.prepare("INSERT INTO KDrama_following (Usernames, following_username) VALUES (?, ?)").bind(currentUser, targetUsername)
      ]);
    }
    return jsonResponse({ success: true, following: !isFollowing });
  } catch (error) {
    console.error("Follow toggle failure:", error);
    return jsonResponse({ error: "Follow toggle failed" }, 500);
  }
}
__name(handleFollowToggle, "handleFollowToggle");

// src/handlers/following.js
init_virtual_unenv_global_polyfill_cloudflare_unenv_preset_node_process();
init_performance2();
async function handleGetFollowing(request, env2, ctx, user) {
  try {
    const url = new URL(request.url);
    const targetUsername = url.searchParams.get("username");
    const currentUserRow = await env2.DB.prepare("SELECT Usernames FROM KDrama_users WHERE uid = ?").bind(user.uid).first();
    if (!currentUserRow) {
      return jsonResponse({ error: "User profile not registered" }, 404);
    }
    const currentUser = currentUserRow.Usernames;
    const searchUser = targetUsername || currentUser;
    const { results } = await env2.DB.prepare(`
      SELECT 
        u.Usernames AS username, 
        u.Display_name AS displayName, 
        u.profile_picture AS profilePicUrl, 
        u.bio,
        CASE WHEN EXISTS (
          SELECT 1 FROM KDrama_following f 
          WHERE f.Usernames = ? AND f.following_username = u.Usernames
        ) THEN 1 ELSE 0 END AS isFollowingByMe
      FROM KDrama_following fl
      JOIN KDrama_users u ON fl.following_username = u.Usernames
      WHERE fl.Usernames = ?
    `).bind(currentUser, searchUser).all();
    const followingList = (results || []).map((r) => ({
      ...r,
      isFollowingByMe: r.isFollowingByMe === 1
    }));
    return jsonResponse({ success: true, following: followingList });
  } catch (error) {
    console.error("Get following failure:", error);
    return jsonResponse({ error: "Failed to fetch following list" }, 500);
  }
}
__name(handleGetFollowing, "handleGetFollowing");

// src/handlers/story.js
init_virtual_unenv_global_polyfill_cloudflare_unenv_preset_node_process();
init_performance2();
async function handleStoryCreate(request, env2, ctx, user) {
  try {
    const { storyUrl, storyLink, storyCaption, storyType, isPremium, layoutMetadata, musicMetadata } = await request.json();
    const currentUserRow = await env2.DB.prepare("SELECT Usernames, role, is_supporter FROM KDrama_users WHERE uid = ?").bind(user.uid).first();
    if (!currentUserRow) {
      return jsonResponse({ error: "User profile not registered" }, 404);
    }
    const currentUser = currentUserRow.Usernames;
    const isPremiumUser = currentUserRow.is_supporter === 1 || currentUserRow.role === "premium";
    const storyCountRow = await env2.DB.prepare(`
      SELECT COUNT(*) AS count 
      FROM KDrama_stories 
      WHERE Usernames = ? AND datetime(story_created_at) >= datetime('now', '-1 day')
    `).bind(currentUser).first();
    const storyCount = storyCountRow ? storyCountRow.count : 0;
    const allowedLimit = isPremiumUser ? 2 : 1;
    if (storyCount >= allowedLimit) {
      return jsonResponse({ error: `Daily story limit reached (${allowedLimit} per day).` }, 403);
    }
    const storyId = crypto.randomUUID();
    await env2.DB.prepare(`
      INSERT INTO KDrama_stories (
        story_id, Usernames, story_link, uid, story_url, story_caption, story_type, story_is_premium,
        layout_metadata, music_metadata
      ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
    `).bind(
      storyId,
      currentUser,
      storyLink || "",
      user.uid,
      storyUrl,
      storyCaption || "",
      storyType || "image",
      isPremium ? 1 : 0,
      layoutMetadata ? typeof layoutMetadata === "string" ? layoutMetadata : JSON.stringify(layoutMetadata) : null,
      musicMetadata ? typeof musicMetadata === "string" ? musicMetadata : JSON.stringify(musicMetadata) : null
    ).run();
    return jsonResponse({ success: true, storyId });
  } catch (error) {
    console.error("Create story failure:", error);
    return jsonResponse({ error: "Failed to create story" }, 500);
  }
}
__name(handleStoryCreate, "handleStoryCreate");
async function handleGetActiveStories(request, env2, ctx, user) {
  try {
    try {
      await env2.DB.prepare("DELETE FROM KDrama_likes WHERE item_id IN (SELECT story_id FROM KDrama_stories WHERE datetime(story_created_at) < datetime('now', '-1 day'))").run();
      await env2.DB.prepare("DELETE FROM KDrama_comments WHERE item_id IN (SELECT story_id FROM KDrama_stories WHERE datetime(story_created_at) < datetime('now', '-1 day'))").run();
      await env2.DB.prepare("DELETE FROM KDrama_stories WHERE datetime(story_created_at) < datetime('now', '-1 day')").run();
    } catch (cleanupError) {
      console.error("Expired story cleanup error:", cleanupError);
    }
    await checkAndMigrateBlocksTable(env2.DB);
    const currentUserRow = await env2.DB.prepare("SELECT Usernames FROM KDrama_users WHERE uid = ?").bind(user.uid).first();
    const currentUser = currentUserRow ? currentUserRow.Usernames : "";
    const { results } = await env2.DB.prepare(`
      SELECT 
        s.*,
        u.Display_name AS displayName,
        u.profile_picture AS profilePicUrl,
        (SELECT 1 FROM KDrama_likes WHERE item_id = s.story_id AND Usernames = ?) AS liked
      FROM KDrama_stories s
      JOIN KDrama_users u ON s.Usernames = u.Usernames
      WHERE datetime(s.story_created_at) >= datetime('now', '-1 day')
        AND s.Usernames NOT IN (SELECT blocked_username FROM KDrama_blocks WHERE blocker_username = ?)
        AND s.Usernames NOT IN (SELECT blocker_username FROM KDrama_blocks WHERE blocked_username = ?)
      ORDER BY s.story_created_at DESC
    `).bind(currentUser, currentUser, currentUser).all();
    const stories = (results || []).map((s) => ({
      storyId: s.story_id,
      username: s.Usernames,
      storyLink: s.story_link,
      storyUrl: s.story_url,
      storyCaption: s.story_caption,
      storyLikes: s.story_likes,
      storyComments: s.story_comments,
      storyShares: s.story_shares,
      storyViews: s.story_views,
      storyType: s.story_type,
      createdAt: s.story_created_at,
      isPremium: s.story_is_premium === 1,
      layoutMetadata: s.layout_metadata ? JSON.parse(s.layout_metadata) : null,
      musicMetadata: s.music_metadata ? JSON.parse(s.music_metadata) : null,
      displayName: s.displayName,
      profilePicUrl: s.profilePicUrl,
      liked: s.liked === 1
    }));
    return jsonResponse({ success: true, stories });
  } catch (error) {
    console.error("Get active stories failure:", error);
    return jsonResponse({ error: "Failed to fetch stories" }, 500);
  }
}
__name(handleGetActiveStories, "handleGetActiveStories");
async function handleStoryDelete(request, env2, ctx, user) {
  try {
    const { storyId } = await request.json();
    if (!storyId) {
      return jsonResponse({ error: "storyId parameter missing" }, 400);
    }
    const currentUserRow = await env2.DB.prepare("SELECT Usernames FROM KDrama_users WHERE uid = ?").bind(user.uid).first();
    if (!currentUserRow) {
      return jsonResponse({ error: "User profile not registered" }, 404);
    }
    const currentUser = currentUserRow.Usernames;
    const story = await env2.DB.prepare("SELECT Usernames FROM KDrama_stories WHERE story_id = ?").bind(storyId).first();
    if (!story) {
      return jsonResponse({ error: "Story not found" }, 404);
    }
    if (story.Usernames !== currentUser) {
      return jsonResponse({ error: "Unauthorized. You cannot delete this story." }, 403);
    }
    await env2.DB.batch([
      env2.DB.prepare("DELETE FROM KDrama_stories WHERE story_id = ?").bind(storyId),
      env2.DB.prepare("DELETE FROM KDrama_likes WHERE item_id = ?").bind(storyId),
      env2.DB.prepare("DELETE FROM KDrama_comments WHERE item_id = ?").bind(storyId)
    ]);
    return jsonResponse({ success: true });
  } catch (error) {
    console.error("Delete story failure:", error);
    return jsonResponse({ error: "Failed to delete story" }, 500);
  }
}
__name(handleStoryDelete, "handleStoryDelete");

// src/handlers/message.js
init_virtual_unenv_global_polyfill_cloudflare_unenv_preset_node_process();
init_performance2();
async function handleUploadPublicKey(request, env2, ctx, user) {
  try {
    const { publicKey, keyVersion } = await request.json();
    if (!publicKey || !keyVersion) {
      return jsonResponse({ error: "Missing publicKey or keyVersion" }, 400);
    }
    const currentUserRow = await env2.DB.prepare("SELECT Usernames FROM KDrama_users WHERE uid = ?").bind(user.uid).first();
    if (!currentUserRow) {
      return jsonResponse({ error: "User profile not registered" }, 404);
    }
    const currentUser = currentUserRow.Usernames;
    await env2.DB.prepare(`
      INSERT INTO KDrama_user_crypto (Username, public_key, key_version, updated_at)
      VALUES (?, ?, ?, CURRENT_TIMESTAMP)
      ON CONFLICT(Username) DO UPDATE SET
        public_key = excluded.public_key,
        key_version = excluded.key_version,
        updated_at = CURRENT_TIMESTAMP
    `).bind(currentUser, publicKey, keyVersion).run();
    return jsonResponse({ success: true });
  } catch (error) {
    console.error("Upload public key failure:", error);
    return jsonResponse({ error: "Failed to upload public key" }, 500);
  }
}
__name(handleUploadPublicKey, "handleUploadPublicKey");
async function handleGetPublicKey(request, env2, ctx, user) {
  try {
    const url = new URL(request.url);
    const targetUsername = url.searchParams.get("username");
    if (!targetUsername) {
      return jsonResponse({ error: "Missing username parameter" }, 400);
    }
    const keyInfo = await env2.DB.prepare(`
      SELECT public_key, key_version FROM KDrama_user_crypto
      WHERE Username = ?
    `).bind(targetUsername).first();
    if (!keyInfo) {
      return jsonResponse({ error: "Public key not found for this user" }, 404);
    }
    return jsonResponse({
      success: true,
      publicKey: keyInfo.public_key,
      keyVersion: keyInfo.key_version
    });
  } catch (error) {
    console.error("Get public key failure:", error);
    return jsonResponse({ error: "Failed to retrieve public key" }, 500);
  }
}
__name(handleGetPublicKey, "handleGetPublicKey");
async function checkAndMigrateMessagesTable(db) {
  try {
    const info = await db.prepare("PRAGMA table_info(KDrama_messages)").all();
    const columns = (info.results || []).map((r) => r.name);
    if (!columns.includes("reply_to_message_id")) {
      await db.prepare("ALTER TABLE KDrama_messages ADD COLUMN reply_to_message_id TEXT").run();
    }
    if (!columns.includes("reply_to_text")) {
      await db.prepare("ALTER TABLE KDrama_messages ADD COLUMN reply_to_text TEXT").run();
    }
    if (!columns.includes("reply_to_username")) {
      await db.prepare("ALTER TABLE KDrama_messages ADD COLUMN reply_to_username TEXT").run();
    }
    await db.prepare(`
      CREATE TABLE IF NOT EXISTS KDrama_deleted_conversations (
        username TEXT NOT NULL,
        contact_username TEXT NOT NULL,
        deleted_at TEXT DEFAULT (CURRENT_TIMESTAMP),
        PRIMARY KEY (username, contact_username)
      )
    `).run();
  } catch (err) {
    console.error("Auto-migration of KDrama_messages failed:", err);
  }
}
__name(checkAndMigrateMessagesTable, "checkAndMigrateMessagesTable");
async function handleSendMessage(request, env2, ctx, user) {
  try {
    const { receiverUsername, encryptedText, iv, keyVersion, replyToMessageId, replyToText, replyToUsername } = await request.json();
    if (!receiverUsername || !encryptedText || !iv) {
      return jsonResponse({ error: "Missing receiverUsername, encryptedText, or iv" }, 400);
    }
    await checkAndMigrateMessagesTable(env2.DB);
    const currentUserRow = await env2.DB.prepare("SELECT Usernames FROM KDrama_users WHERE uid = ?").bind(user.uid).first();
    if (!currentUserRow) {
      return jsonResponse({ error: "User profile not registered" }, 404);
    }
    const senderUsername = currentUserRow.Usernames;
    const receiverExists = await env2.DB.prepare("SELECT Usernames FROM KDrama_users WHERE LOWER(Usernames) = LOWER(?)").bind(receiverUsername).first();
    if (!receiverExists) {
      return jsonResponse({ error: "Receiver username not registered" }, 404);
    }
    const exactReceiverUsername = receiverExists.Usernames;
    const isBlocked = await env2.DB.prepare(`
      SELECT 1 FROM KDrama_blocks 
      WHERE (LOWER(blocker_username) = LOWER(?) AND LOWER(blocked_username) = LOWER(?))
         OR (LOWER(blocker_username) = LOWER(?) AND LOWER(blocked_username) = LOWER(?))
    `).bind(senderUsername, exactReceiverUsername, exactReceiverUsername, senderUsername).first();
    if (isBlocked) {
      return jsonResponse({ error: "Messaging unavailable due to user blocking." }, 403);
    }
    const isOfficialSender = senderUsername.toLowerCase() === "korean_insta_officials" || senderUsername.toLowerCase() === "korean_insta_official";
    if (!isOfficialSender) {
      const counts = await env2.DB.prepare(`
        SELECT 
          (SELECT COUNT(*) FROM KDrama_messages 
           WHERE LOWER(sender_username) = LOWER(?) AND LOWER(receiver_username) = LOWER(?)
             AND created_at > COALESCE((SELECT deleted_at FROM KDrama_deleted_conversations WHERE LOWER(username) = LOWER(?) AND LOWER(contact_username) = LOWER(?)), '1970-01-01 00:00:00')
          ) AS mySent,
          (SELECT COUNT(*) FROM KDrama_messages 
           WHERE LOWER(sender_username) = LOWER(?) AND LOWER(receiver_username) = LOWER(?)
             AND created_at > COALESCE((SELECT deleted_at FROM KDrama_deleted_conversations WHERE LOWER(username) = LOWER(?) AND LOWER(contact_username) = LOWER(?)), '1970-01-01 00:00:00')
          ) AS contactSent
      `).bind(
        senderUsername,
        exactReceiverUsername,
        senderUsername,
        exactReceiverUsername,
        exactReceiverUsername,
        senderUsername,
        senderUsername,
        exactReceiverUsername
      ).first();
      if (counts && counts.mySent > 0 && counts.contactSent === 0) {
        return jsonResponse({ error: "You must wait for a response before sending more messages." }, 403);
      }
    }
    const messageId = crypto.randomUUID();
    await env2.DB.prepare(`
      INSERT INTO KDrama_messages (
        message_id, sender_username, receiver_username, encrypted_text, iv, key_version,
        reply_to_message_id, reply_to_text, reply_to_username
      ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
    `).bind(
      messageId,
      senderUsername,
      exactReceiverUsername,
      encryptedText,
      iv,
      keyVersion || null,
      replyToMessageId || null,
      replyToText || null,
      replyToUsername || null
    ).run();
    return jsonResponse({ success: true, messageId });
  } catch (error) {
    console.error("Send message failure:", error);
    return jsonResponse({ error: "Failed to send message" }, 500);
  }
}
__name(handleSendMessage, "handleSendMessage");
async function handleGetMessages(request, env2, ctx, user) {
  try {
    const url = new URL(request.url);
    const contactUsername = url.searchParams.get("contactUsername");
    if (!contactUsername) {
      return jsonResponse({ error: "Missing contactUsername parameter" }, 400);
    }
    await checkAndMigrateMessagesTable(env2.DB);
    const currentUserRow = await env2.DB.prepare("SELECT Usernames FROM KDrama_users WHERE uid = ?").bind(user.uid).first();
    if (!currentUserRow) {
      return jsonResponse({ error: "User profile not registered" }, 404);
    }
    const currentUser = currentUserRow.Usernames;
    const { results } = await env2.DB.prepare(`
      SELECT * FROM KDrama_messages 
      WHERE ((LOWER(sender_username) = LOWER(?) AND LOWER(receiver_username) = LOWER(?))
         OR (LOWER(sender_username) = LOWER(?) AND LOWER(receiver_username) = LOWER(?)))
         AND created_at > COALESCE((SELECT deleted_at FROM KDrama_deleted_conversations WHERE LOWER(username) = LOWER(?) AND LOWER(contact_username) = LOWER(?)), '1970-01-01 00:00:00')
      ORDER BY created_at ASC
    `).bind(currentUser, contactUsername, contactUsername, currentUser, currentUser, contactUsername).all();
    await env2.DB.prepare(`
      UPDATE KDrama_messages 
      SET is_read = 1 
      WHERE LOWER(sender_username) = LOWER(?) AND LOWER(receiver_username) = LOWER(?) AND is_read = 0
    `).bind(contactUsername, currentUser).run();
    const messages = (results || []).map((m) => ({
      messageId: m.message_id,
      senderUsername: m.sender_username,
      receiverUsername: m.receiver_username,
      encryptedText: m.encrypted_text,
      iv: m.iv,
      keyVersion: m.key_version,
      isRead: m.is_read === 1,
      createdAt: m.created_at,
      replyToMessageId: m.reply_to_message_id || null,
      replyToText: m.reply_to_text || null,
      replyToUsername: m.reply_to_username || null
    }));
    return jsonResponse({ success: true, messages });
  } catch (error) {
    console.error("Get messages failure:", error);
    return jsonResponse({ error: "Failed to load messages" }, 500);
  }
}
__name(handleGetMessages, "handleGetMessages");
async function handleGetConversations(request, env2, ctx, user) {
  try {
    await checkAndMigrateMessagesTable(env2.DB);
    const currentUserRow = await env2.DB.prepare("SELECT Usernames FROM KDrama_users WHERE uid = ?").bind(user.uid).first();
    if (!currentUserRow) {
      return jsonResponse({ error: "User profile not registered" }, 404);
    }
    const currentUser = currentUserRow.Usernames;
    const { results } = await env2.DB.prepare(`
      SELECT 
        c.contact_username,
        u.Display_name AS displayName,
        u.profile_picture AS profilePicUrl,
        (
          SELECT encrypted_text FROM KDrama_messages 
          WHERE ((LOWER(sender_username) = LOWER(?) AND LOWER(receiver_username) = LOWER(c.contact_username))
             OR (LOWER(sender_username) = LOWER(c.contact_username) AND LOWER(receiver_username) = LOWER(?)))
             AND created_at > COALESCE(dc.deleted_at, '1970-01-01 00:00:00')
          ORDER BY created_at DESC LIMIT 1
        ) AS lastMessage,
        (
          SELECT created_at FROM KDrama_messages 
          WHERE ((LOWER(sender_username) = LOWER(?) AND LOWER(receiver_username) = LOWER(c.contact_username))
             OR (LOWER(sender_username) = LOWER(c.contact_username) AND LOWER(receiver_username) = LOWER(?)))
             AND created_at > COALESCE(dc.deleted_at, '1970-01-01 00:00:00')
          ORDER BY created_at DESC LIMIT 1
        ) AS lastMessageTime,
        (
          SELECT COUNT(*) FROM KDrama_messages 
          WHERE LOWER(sender_username) = LOWER(c.contact_username) AND LOWER(receiver_username) = LOWER(?) AND is_read = 0
             AND created_at > COALESCE(dc.deleted_at, '1970-01-01 00:00:00')
        ) AS unreadCount
      FROM (
        SELECT DISTINCT
          CASE WHEN LOWER(sender_username) = LOWER(?) THEN receiver_username ELSE sender_username END AS contact_username
        FROM KDrama_messages
        WHERE LOWER(sender_username) = LOWER(?) OR LOWER(receiver_username) = LOWER(?)
      ) c
      JOIN KDrama_users u ON LOWER(c.contact_username) = LOWER(u.Usernames)
      LEFT JOIN KDrama_deleted_conversations dc 
        ON LOWER(dc.username) = LOWER(?) AND LOWER(dc.contact_username) = LOWER(c.contact_username)
      WHERE lastMessageTime IS NOT NULL
      ORDER BY lastMessageTime DESC
    `).bind(
      currentUser,
      currentUser,
      currentUser,
      currentUser,
      currentUser,
      currentUser,
      currentUser,
      currentUser,
      currentUser
    ).all();
    const conversations = (results || []).map((r) => ({
      username: r.contact_username,
      displayName: r.displayName,
      profilePicUrl: r.profilePicUrl,
      lastMessage: r.lastMessage,
      lastMessageTime: r.lastMessageTime,
      unreadCount: r.unreadCount
    }));
    return jsonResponse({ success: true, conversations });
  } catch (error) {
    console.error("Get conversations failure:", error);
    return jsonResponse({ error: "Failed to load conversations" }, 500);
  }
}
__name(handleGetConversations, "handleGetConversations");
async function handleEditMessage(request, env2, ctx, user) {
  try {
    const { messageId, newText } = await request.json();
    if (!messageId || !newText) {
      return jsonResponse({ error: "Missing messageId or newText" }, 400);
    }
    const currentUserRow = await env2.DB.prepare("SELECT Usernames FROM KDrama_users WHERE uid = ?").bind(user.uid).first();
    if (!currentUserRow) {
      return jsonResponse({ error: "User profile not registered" }, 404);
    }
    const senderUsername = currentUserRow.Usernames;
    await env2.DB.prepare(`
      UPDATE KDrama_messages 
      SET encrypted_text = ? 
      WHERE message_id = ? AND sender_username = ?
    `).bind(newText, messageId, senderUsername).run();
    return jsonResponse({ success: true });
  } catch (error) {
    console.error("Edit message failure:", error);
    return jsonResponse({ error: "Failed to edit message" }, 500);
  }
}
__name(handleEditMessage, "handleEditMessage");
async function handleDeleteMessage(request, env2, ctx, user) {
  try {
    const { messageId } = await request.json();
    if (!messageId) {
      return jsonResponse({ error: "Missing messageId" }, 400);
    }
    const currentUserRow = await env2.DB.prepare("SELECT Usernames FROM KDrama_users WHERE uid = ?").bind(user.uid).first();
    if (!currentUserRow) {
      return jsonResponse({ error: "User profile not registered" }, 404);
    }
    const senderUsername = currentUserRow.Usernames;
    await env2.DB.prepare(`
      DELETE FROM KDrama_messages 
      WHERE message_id = ? AND sender_username = ?
    `).bind(messageId, senderUsername).run();
    return jsonResponse({ success: true });
  } catch (error) {
    console.error("Delete message failure:", error);
    return jsonResponse({ error: "Failed to delete message" }, 500);
  }
}
__name(handleDeleteMessage, "handleDeleteMessage");
async function handleDeleteConversation(request, env2, ctx, user) {
  try {
    const { contactUsername, deleteSentMessages } = await request.json();
    if (!contactUsername) {
      return jsonResponse({ error: "Missing contactUsername" }, 400);
    }
    const currentUserRow = await env2.DB.prepare("SELECT Usernames FROM KDrama_users WHERE uid = ?").bind(user.uid).first();
    if (!currentUserRow) {
      return jsonResponse({ error: "User profile not registered" }, 404);
    }
    const currentUser = currentUserRow.Usernames;
    await checkAndMigrateMessagesTable(env2.DB);
    if (deleteSentMessages === true) {
      await env2.DB.prepare(`
        DELETE FROM KDrama_messages 
        WHERE (LOWER(sender_username) = LOWER(?) AND LOWER(receiver_username) = LOWER(?))
           OR (LOWER(sender_username) = LOWER(?) AND LOWER(receiver_username) = LOWER(?))
      `).bind(currentUser, contactUsername, contactUsername, currentUser).run();
      await env2.DB.prepare(`
        DELETE FROM KDrama_deleted_conversations
        WHERE (LOWER(username) = LOWER(?) AND LOWER(contact_username) = LOWER(?))
           OR (LOWER(username) = LOWER(?) AND LOWER(contact_username) = LOWER(?))
      `).bind(currentUser, contactUsername, contactUsername, currentUser).run();
    } else {
      await env2.DB.prepare(`
        DELETE FROM KDrama_messages 
        WHERE LOWER(receiver_username) = LOWER(?) AND LOWER(sender_username) = LOWER(?)
      `).bind(currentUser, contactUsername).run();
      await env2.DB.prepare(`
        INSERT INTO KDrama_deleted_conversations (username, contact_username, deleted_at)
        VALUES (?, ?, datetime('now'))
        ON CONFLICT(username, contact_username) DO UPDATE SET deleted_at = datetime('now')
      `).bind(currentUser, contactUsername).run();
    }
    return jsonResponse({ success: true, message: "Conversation deleted successfully" });
  } catch (error) {
    console.error("Delete conversation failure:", error);
    return jsonResponse({ error: "Failed to delete conversation" }, 500);
  }
}
__name(handleDeleteConversation, "handleDeleteConversation");

// src/handlers/post.js
init_virtual_unenv_global_polyfill_cloudflare_unenv_preset_node_process();
init_performance2();
async function handlePostCreate(request, env2, ctx, user) {
  try {
    const {
      postLink,
      postUrl,
      postUrl1080p,
      postUrl720p,
      postUrl480p,
      postCaption,
      postType,
      isPremium,
      layoutMetadata,
      musicMetadata
    } = await request.json();
    const currentUserRow = await env2.DB.prepare("SELECT Usernames FROM KDrama_users WHERE uid = ?").bind(user.uid).first();
    if (!currentUserRow) {
      return jsonResponse({ error: "User profile not registered" }, 404);
    }
    const postId = crypto.randomUUID();
    await env2.DB.prepare(`
      INSERT INTO KDrama_posts (
        post_id, Usernames, post_link, uid, post_url, 
        post_url_1080p, post_url_720p, post_url_480p, 
        post_caption, post_type, post_is_premium,
        layout_metadata, music_metadata
      ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
    `).bind(
      postId,
      currentUserRow.Usernames,
      postLink || "",
      user.uid,
      postUrl || null,
      postUrl1080p || null,
      postUrl720p || null,
      postUrl480p || null,
      postCaption || "",
      postType || "image",
      isPremium ? 1 : 0,
      layoutMetadata ? typeof layoutMetadata === "string" ? layoutMetadata : JSON.stringify(layoutMetadata) : null,
      musicMetadata ? typeof musicMetadata === "string" ? musicMetadata : JSON.stringify(musicMetadata) : null
    ).run();
    return jsonResponse({ success: true, postId });
  } catch (error) {
    console.error("Create post failure:", error);
    return jsonResponse({ error: "Failed to create post" }, 500);
  }
}
__name(handlePostCreate, "handlePostCreate");
async function handleFeedGet(request, env2, ctx, user) {
  try {
    const url = new URL(request.url);
    const feedType = url.searchParams.get("type") || "both";
    const targetUsername = url.searchParams.get("username") || "";
    await checkAndMigrateBlocksTable(env2.DB);
    const currentUserRow = await env2.DB.prepare("SELECT Usernames FROM KDrama_users WHERE uid = ?").bind(user.uid).first();
    if (!currentUserRow) {
      return jsonResponse({ error: "User profile not registered" }, 404);
    }
    const currentUser = currentUserRow.Usernames;
    let feedItems = [];
    if (feedType === "posts" || feedType === "both") {
      let query = `
        SELECT 
          p.post_id AS id,
          p.Usernames AS username,
          p.post_link AS link,
          p.post_url AS url,
          p.post_url_1080p AS url_1080p,
          p.post_url_720p AS url_720p,
          p.post_url_480p AS url_480p,
          p.post_caption AS caption,
          p.post_likes AS likes,
          p.post_comments AS comments,
          p.post_shares AS shares,
          p.post_views AS views,
          p.post_type AS postType,
          'post' AS itemType,
          p.post_created_at AS createdAt,
          p.post_is_premium AS isPremium,
          p.layout_metadata AS layoutMetadata,
          p.music_metadata AS musicMetadata,
          u.Display_name AS displayName,
          u.profile_picture AS profilePicUrl,
          CASE WHEN EXISTS (
            SELECT 1 FROM KDrama_likes WHERE Usernames = ? AND item_id = p.post_id
          ) THEN 1 ELSE 0 END AS isLiked,
          CASE WHEN EXISTS (
            SELECT 1 FROM KDrama_following f WHERE f.Usernames = ? AND f.following_username = p.Usernames
          ) THEN 1 ELSE 0 END AS isFollowingByMe
        FROM KDrama_posts p
        JOIN KDrama_users u ON p.Usernames = u.Usernames
        WHERE p.Usernames NOT IN (SELECT blocked_username FROM KDrama_blocks WHERE blocker_username = ?)
          AND p.Usernames NOT IN (SELECT blocker_username FROM KDrama_blocks WHERE blocked_username = ?)
      `;
      let stmt;
      if (targetUsername) {
        query += " AND p.Usernames = ?";
        stmt = env2.DB.prepare(query).bind(currentUser, currentUser, currentUser, currentUser, targetUsername);
      } else {
        stmt = env2.DB.prepare(query).bind(currentUser, currentUser, currentUser, currentUser);
      }
      const { results: posts } = await stmt.all();
      if (posts) feedItems.push(...posts);
    }
    if (feedType === "reels" || feedType === "both") {
      let query = `
        SELECT 
          r.reel_id AS id,
          r.Usernames AS username,
          NULL AS link,
          r.reel_url AS url,
          r.reel_url_1080p AS url_1080p,
          r.reel_url_720p AS url_720p,
          r.reel_url_480p AS url_480p,
          r.reel_caption AS caption,
          r.reel_likes AS likes,
          r.reel_comments AS comments,
          r.reel_shares AS shares,
          r.reel_views AS views,
          'video' AS postType,
          'reel' AS itemType,
          r.reel_created_at AS createdAt,
          r.reel_is_premium AS isPremium,
          r.layout_metadata AS layoutMetadata,
          r.music_metadata AS musicMetadata,
          u.Display_name AS displayName,
          u.profile_picture AS profilePicUrl,
          CASE WHEN EXISTS (
            SELECT 1 FROM KDrama_likes WHERE Usernames = ? AND item_id = r.reel_id
          ) THEN 1 ELSE 0 END AS isLiked,
          CASE WHEN EXISTS (
            SELECT 1 FROM KDrama_following f WHERE f.Usernames = ? AND f.following_username = r.Usernames
          ) THEN 1 ELSE 0 END AS isFollowingByMe
        FROM KDrama_reels r
        JOIN KDrama_users u ON r.Usernames = u.Usernames
        WHERE r.Usernames NOT IN (SELECT blocked_username FROM KDrama_blocks WHERE blocker_username = ?)
          AND r.Usernames NOT IN (SELECT blocker_username FROM KDrama_blocks WHERE blocked_username = ?)
      `;
      let stmt;
      if (targetUsername) {
        query += " AND r.Usernames = ?";
        stmt = env2.DB.prepare(query).bind(currentUser, currentUser, currentUser, currentUser, targetUsername);
      } else {
        stmt = env2.DB.prepare(query).bind(currentUser, currentUser, currentUser, currentUser);
      }
      const { results: reels } = await stmt.all();
      if (reels) feedItems.push(...reels);
    }
    feedItems.sort((a, b) => new Date(b.createdAt) - new Date(a.createdAt));
    const feed = feedItems.map((item) => ({
      ...item,
      isPremium: item.isPremium === 1,
      isLiked: item.isLiked === 1,
      isFollowingByMe: item.isFollowingByMe === 1,
      layoutMetadata: item.layoutMetadata ? JSON.parse(item.layoutMetadata) : null,
      musicMetadata: item.musicMetadata ? JSON.parse(item.musicMetadata) : null
    }));
    return jsonResponse({ success: true, feed });
  } catch (error) {
    console.error("Get feed failure:", error);
    return jsonResponse({ error: "Failed to load feed" }, 500);
  }
}
__name(handleFeedGet, "handleFeedGet");
async function handleLikeToggle(request, env2, ctx, user) {
  try {
    const { itemId, itemType } = await request.json();
    const currentUserRow = await env2.DB.prepare("SELECT Usernames FROM KDrama_users WHERE uid = ?").bind(user.uid).first();
    if (!currentUserRow) {
      return jsonResponse({ error: "User profile not registered" }, 404);
    }
    const currentUser = currentUserRow.Usernames;
    const existing = await env2.DB.prepare("SELECT 1 FROM KDrama_likes WHERE Usernames = ? AND item_id = ?").bind(currentUser, itemId).first();
    const isLiked = !!existing;
    if (isLiked) {
      if (itemType === "post") {
        await env2.DB.batch([
          env2.DB.prepare("DELETE FROM KDrama_likes WHERE Usernames = ? AND item_id = ?").bind(currentUser, itemId),
          env2.DB.prepare("UPDATE KDrama_posts SET post_likes = MAX(0, post_likes - 1) WHERE post_id = ?").bind(itemId)
        ]);
      } else if (itemType === "story") {
        await env2.DB.batch([
          env2.DB.prepare("DELETE FROM KDrama_likes WHERE Usernames = ? AND item_id = ?").bind(currentUser, itemId),
          env2.DB.prepare("UPDATE KDrama_stories SET story_likes = MAX(0, story_likes - 1) WHERE story_id = ?").bind(itemId)
        ]);
      } else {
        await env2.DB.batch([
          env2.DB.prepare("DELETE FROM KDrama_likes WHERE Usernames = ? AND item_id = ?").bind(currentUser, itemId),
          env2.DB.prepare("UPDATE KDrama_reels SET reel_likes = MAX(0, reel_likes - 1) WHERE reel_id = ?").bind(itemId)
        ]);
      }
    } else {
      const likeId = crypto.randomUUID();
      if (itemType === "post") {
        await env2.DB.batch([
          env2.DB.prepare("INSERT INTO KDrama_likes (like_id, item_id, item_type, Usernames) VALUES (?, ?, ?, ?)").bind(likeId, itemId, itemType, currentUser),
          env2.DB.prepare("UPDATE KDrama_posts SET post_likes = post_likes + 1 WHERE post_id = ?").bind(itemId)
        ]);
      } else if (itemType === "story") {
        await env2.DB.batch([
          env2.DB.prepare("INSERT INTO KDrama_likes (like_id, item_id, item_type, Usernames) VALUES (?, ?, ?, ?)").bind(likeId, itemId, itemType, currentUser),
          env2.DB.prepare("UPDATE KDrama_stories SET story_likes = story_likes + 1 WHERE story_id = ?").bind(itemId)
        ]);
      } else {
        await env2.DB.batch([
          env2.DB.prepare("INSERT INTO KDrama_likes (like_id, item_id, item_type, Usernames) VALUES (?, ?, ?, ?)").bind(likeId, itemId, itemType, currentUser),
          env2.DB.prepare("UPDATE KDrama_reels SET reel_likes = reel_likes + 1 WHERE reel_id = ?").bind(itemId)
        ]);
      }
    }
    return jsonResponse({ success: true, liked: !isLiked });
  } catch (error) {
    console.error("Like toggle failure:", error);
    return jsonResponse({ error: "Failed to toggle like status" }, 500);
  }
}
__name(handleLikeToggle, "handleLikeToggle");
async function handleCommentCreate(request, env2, ctx, user) {
  try {
    const { itemId, itemType, commentText } = await request.json();
    const currentUserRow = await env2.DB.prepare("SELECT Usernames FROM KDrama_users WHERE uid = ?").bind(user.uid).first();
    if (!currentUserRow) {
      return jsonResponse({ error: "User profile not registered" }, 404);
    }
    const currentUser = currentUserRow.Usernames;
    const commentId = crypto.randomUUID();
    if (itemType === "post") {
      await env2.DB.batch([
        env2.DB.prepare("INSERT INTO KDrama_comments (comment_id, item_id, item_type, Usernames, comment_text) VALUES (?, ?, ?, ?, ?)").bind(commentId, itemId, itemType, currentUser, commentText),
        env2.DB.prepare("UPDATE KDrama_posts SET post_comments = post_comments + 1 WHERE post_id = ?").bind(itemId)
      ]);
    } else if (itemType === "story") {
      await env2.DB.batch([
        env2.DB.prepare("INSERT INTO KDrama_comments (comment_id, item_id, item_type, Usernames, comment_text) VALUES (?, ?, ?, ?, ?)").bind(commentId, itemId, itemType, currentUser, commentText),
        env2.DB.prepare("UPDATE KDrama_stories SET story_comments = story_comments + 1 WHERE story_id = ?").bind(itemId)
      ]);
    } else {
      await env2.DB.batch([
        env2.DB.prepare("INSERT INTO KDrama_comments (comment_id, item_id, item_type, Usernames, comment_text) VALUES (?, ?, ?, ?, ?)").bind(commentId, itemId, itemType, currentUser, commentText),
        env2.DB.prepare("UPDATE KDrama_reels SET reel_comments = reel_comments + 1 WHERE reel_id = ?").bind(itemId)
      ]);
    }
    return jsonResponse({ success: true, commentId });
  } catch (error) {
    console.error("Create comment failure:", error);
    return jsonResponse({ error: "Failed to add comment" }, 500);
  }
}
__name(handleCommentCreate, "handleCommentCreate");
async function handleGetComments(request, env2, ctx, user) {
  try {
    const url = new URL(request.url);
    const itemId = url.searchParams.get("itemId");
    if (!itemId) {
      return jsonResponse({ error: "itemId parameter missing" }, 400);
    }
    const { results } = await env2.DB.prepare(`
      SELECT 
        c.comment_id AS commentId,
        c.comment_text AS commentText,
        c.created_at AS createdAt,
        c.Usernames AS username,
        u.Display_name AS displayName,
        u.profile_picture AS profilePicUrl
      FROM KDrama_comments c
      JOIN KDrama_users u ON c.Usernames = u.Usernames
      WHERE c.item_id = ?
      ORDER BY c.created_at ASC
    `).bind(itemId).all();
    return jsonResponse({ success: true, comments: results || [] });
  } catch (error) {
    console.error("Get comments failure:", error);
    return jsonResponse({ error: "Failed to fetch comments" }, 500);
  }
}
__name(handleGetComments, "handleGetComments");
async function handlePostDelete(request, env2, ctx, user) {
  try {
    const { postId } = await request.json();
    if (!postId) {
      return jsonResponse({ error: "postId parameter missing" }, 400);
    }
    const currentUserRow = await env2.DB.prepare("SELECT Usernames FROM KDrama_users WHERE uid = ?").bind(user.uid).first();
    if (!currentUserRow) {
      return jsonResponse({ error: "User profile not registered" }, 404);
    }
    const currentUser = currentUserRow.Usernames;
    const post = await env2.DB.prepare("SELECT Usernames FROM KDrama_posts WHERE post_id = ?").bind(postId).first();
    if (!post) {
      return jsonResponse({ error: "Post not found" }, 404);
    }
    if (post.Usernames !== currentUser) {
      return jsonResponse({ error: "Unauthorized. Only the author can delete this post." }, 403);
    }
    await env2.DB.batch([
      env2.DB.prepare("DELETE FROM KDrama_posts WHERE post_id = ?").bind(postId),
      env2.DB.prepare("DELETE FROM KDrama_likes WHERE item_id = ?").bind(postId),
      env2.DB.prepare("DELETE FROM KDrama_comments WHERE item_id = ?").bind(postId),
      env2.DB.prepare("DELETE FROM KDrama_views WHERE item_id = ?").bind(postId)
    ]);
    return jsonResponse({ success: true });
  } catch (error) {
    console.error("Post delete failure:", error);
    return jsonResponse({ error: "Failed to delete post" }, 500);
  }
}
__name(handlePostDelete, "handlePostDelete");
async function handleCommentDelete(request, env2, ctx, user) {
  try {
    const { commentId } = await request.json();
    if (!commentId) {
      return jsonResponse({ error: "commentId parameter missing" }, 400);
    }
    const currentUserRow = await env2.DB.prepare("SELECT Usernames FROM KDrama_users WHERE uid = ?").bind(user.uid).first();
    if (!currentUserRow) {
      return jsonResponse({ error: "User profile not registered" }, 404);
    }
    const currentUser = currentUserRow.Usernames;
    const comment = await env2.DB.prepare("SELECT Usernames, item_id, item_type FROM KDrama_comments WHERE comment_id = ?").bind(commentId).first();
    if (!comment) {
      return jsonResponse({ error: "Comment not found" }, 404);
    }
    let isPostAuthor = false;
    if (comment.item_type === "post") {
      const post = await env2.DB.prepare("SELECT Usernames FROM KDrama_posts WHERE post_id = ?").bind(comment.item_id).first();
      if (post && post.Usernames === currentUser) {
        isPostAuthor = true;
      }
    } else if (comment.item_type === "story") {
      const story = await env2.DB.prepare("SELECT Usernames FROM KDrama_stories WHERE story_id = ?").bind(comment.item_id).first();
      if (story && story.Usernames === currentUser) {
        isPostAuthor = true;
      }
    } else {
      const reel = await env2.DB.prepare("SELECT Usernames FROM KDrama_reels WHERE reel_id = ?").bind(comment.item_id).first();
      if (reel && reel.Usernames === currentUser) {
        isPostAuthor = true;
      }
    }
    if (comment.Usernames !== currentUser && !isPostAuthor) {
      return jsonResponse({ error: "Unauthorized. You cannot delete this comment." }, 403);
    }
    if (comment.item_type === "post") {
      await env2.DB.batch([
        env2.DB.prepare("DELETE FROM KDrama_comments WHERE comment_id = ?").bind(commentId),
        env2.DB.prepare("UPDATE KDrama_posts SET post_comments = max(0, post_comments - 1) WHERE post_id = ?").bind(comment.item_id)
      ]);
    } else if (comment.item_type === "story") {
      await env2.DB.batch([
        env2.DB.prepare("DELETE FROM KDrama_comments WHERE comment_id = ?").bind(commentId),
        env2.DB.prepare("UPDATE KDrama_stories SET story_comments = max(0, story_comments - 1) WHERE story_id = ?").bind(comment.item_id)
      ]);
    } else {
      await env2.DB.batch([
        env2.DB.prepare("DELETE FROM KDrama_comments WHERE comment_id = ?").bind(commentId),
        env2.DB.prepare("UPDATE KDrama_reels SET reel_comments = max(0, reel_comments - 1) WHERE reel_id = ?").bind(comment.item_id)
      ]);
    }
    return jsonResponse({ success: true });
  } catch (error) {
    console.error("Comment delete failure:", error);
    return jsonResponse({ error: "Failed to delete comment" }, 500);
  }
}
__name(handleCommentDelete, "handleCommentDelete");
async function handleIncrementView(request, env2, ctx, user) {
  try {
    const { itemId, type } = await request.json();
    if (!itemId || !type) {
      return jsonResponse({ error: "Missing itemId or type" }, 400);
    }
    const currentUserRow = await env2.DB.prepare("SELECT Usernames FROM KDrama_users WHERE uid = ?").bind(user.uid).first();
    if (!currentUserRow) {
      return jsonResponse({ error: "User profile not registered" }, 404);
    }
    const currentUser = currentUserRow.Usernames;
    let authorUsername = "";
    if (type === "story") {
      const story = await env2.DB.prepare("SELECT Usernames FROM KDrama_stories WHERE story_id = ?").bind(itemId).first();
      if (story) authorUsername = story.Usernames;
    } else if (type === "reel") {
      const reel = await env2.DB.prepare("SELECT Usernames FROM KDrama_reels WHERE reel_id = ?").bind(itemId).first();
      if (reel) authorUsername = reel.Usernames;
    } else {
      const post = await env2.DB.prepare("SELECT Usernames FROM KDrama_posts WHERE post_id = ?").bind(itemId).first();
      if (post) authorUsername = post.Usernames;
    }
    if (authorUsername && authorUsername.toLowerCase() === currentUser.toLowerCase()) {
      return jsonResponse({ success: true, message: "Self view not counted" });
    }
    const existingView = await env2.DB.prepare("SELECT 1 FROM KDrama_views WHERE item_id = ? AND Usernames = ?").bind(itemId, currentUser).first();
    if (existingView) {
      return jsonResponse({ success: true, message: "View already recorded" });
    }
    const viewId = crypto.randomUUID();
    await env2.DB.prepare("INSERT INTO KDrama_views (view_id, item_id, item_type, Usernames) VALUES (?, ?, ?, ?)").bind(viewId, itemId, type, currentUser).run();
    if (type === "story") {
      await env2.DB.prepare(`
        UPDATE KDrama_stories 
        SET story_views = story_views + 1 
        WHERE story_id = ?
      `).bind(itemId).run();
    } else if (type === "reel") {
      await env2.DB.prepare(`
        UPDATE KDrama_reels 
        SET reel_views = reel_views + 1 
        WHERE reel_id = ?
      `).bind(itemId).run();
    } else {
      await env2.DB.prepare(`
        UPDATE KDrama_posts 
        SET post_views = post_views + 1 
        WHERE post_id = ?
      `).bind(itemId).run();
    }
    return jsonResponse({ success: true });
  } catch (error) {
    console.error("Increment view failure:", error);
    return jsonResponse({ error: "Failed to increment view" }, 500);
  }
}
__name(handleIncrementView, "handleIncrementView");

// src/handlers/reels.js
init_virtual_unenv_global_polyfill_cloudflare_unenv_preset_node_process();
init_performance2();
async function handleReelCreate(request, env2, ctx, user) {
  try {
    const {
      reelUrl,
      reelUrl1080p,
      reelUrl720p,
      reelUrl480p,
      reelCaption,
      reelType,
      isPremium,
      layoutMetadata,
      musicMetadata
    } = await request.json();
    const currentUserRow = await env2.DB.prepare("SELECT Usernames FROM KDrama_users WHERE uid = ?").bind(user.uid).first();
    if (!currentUserRow) {
      return jsonResponse({ error: "User profile not registered" }, 404);
    }
    const reelId = crypto.randomUUID();
    await env2.DB.prepare(`
      INSERT INTO KDrama_reels (
        reel_id, Usernames, uid, reel_url, 
        reel_url_1080p, reel_url_720p, reel_url_480p, 
        reel_caption, reel_type, reel_is_premium,
        layout_metadata, music_metadata
      ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
    `).bind(
      reelId,
      currentUserRow.Usernames,
      user.uid,
      reelUrl || null,
      reelUrl1080p || null,
      reelUrl720p || null,
      reelUrl480p || null,
      reelCaption || "",
      reelType || "video",
      isPremium ? 1 : 0,
      layoutMetadata ? typeof layoutMetadata === "string" ? layoutMetadata : JSON.stringify(layoutMetadata) : null,
      musicMetadata ? typeof musicMetadata === "string" ? musicMetadata : JSON.stringify(musicMetadata) : null
    ).run();
    return jsonResponse({ success: true, reelId });
  } catch (error) {
    console.error("Create reel failure:", error);
    return jsonResponse({ error: "Failed to create reel" }, 500);
  }
}
__name(handleReelCreate, "handleReelCreate");

// worker.js
var worker_default = {
  async fetch(request, env2, ctx) {
    const url = new URL(request.url);
    if (url.pathname.startsWith("/media/")) {
      try {
        const key = url.pathname.substring(7);
        const object = await env2.VIDEO_BUCKET.get(key);
        if (!object) {
          return new Response("Media not found", {
            status: 404,
            headers: { "Access-Control-Allow-Origin": "*" }
          });
        }
        const headers = new Headers();
        object.writeHttpMetadata(headers);
        headers.set("etag", object.httpEtag);
        headers.set("Access-Control-Allow-Origin", "*");
        return new Response(object.body, { headers });
      } catch (err) {
        console.error("R2 media read failure:", err.message);
        return new Response("Failed to fetch media", {
          status: 500,
          headers: { "Access-Control-Allow-Origin": "*" }
        });
      }
    }
    if (request.method === "OPTIONS") {
      return new Response(null, {
        headers: {
          "Access-Control-Allow-Origin": "*",
          "Access-Control-Allow-Methods": "GET, POST, OPTIONS",
          "Access-Control-Allow-Headers": "Content-Type, Authorization, X-App-Version",
          "Access-Control-Max-Age": "86400"
        }
      });
    }
    try {
      const securedPaths = [
        "/user/dashboard",
        "/title/unlock",
        "/download/validate",
        "/user/profile/update",
        "/user/register",
        "/user/search",
        "/user/info",
        "/user/block-toggle",
        "/user/watch-history/sync",
        "/user/bookmarks/sync",
        "/watch-together/room/create",
        "/watch-together/room/join",
        "/watch-together/room/sync",
        "/watch-together/room/state",
        "/user/follow-toggle",
        "/user/followers",
        "/user/following",
        "/story/create",
        "/story/active",
        "/story/delete",
        "/post/create",
        "/reel/create",
        "/feed",
        "/like/toggle",
        "/comment/create",
        "/comment/get",
        "/post/delete",
        "/comment/delete",
        "/upload/video-target",
        "/crypto/public-key/upload",
        "/crypto/public-key/get",
        "/message/send",
        "/message/get",
        "/message/conversations",
        "/message/edit",
        "/message/delete",
        "/message/delete-conversation",
        "/user/profile/options",
        "/user/unlock-history",
        "/view/increment"
      ];
      const isSecured = securedPaths.includes(url.pathname);
      if (isSecured) {
        const clientVersion = request.headers.get("X-App-Version");
        if (!clientVersion) {
          console.warn(`X-App-Version header is missing on secured path: ${url.pathname}`);
        }
        let minAllowedVersion = null;
        let updateUrl = null;
        const now = Date.now();
        if (globalThis.cachedMinVersion && globalThis.cachedMinVersionExpiry > now) {
          minAllowedVersion = globalThis.cachedMinVersion;
          updateUrl = globalThis.cachedUpdateUrl;
        } else {
          if (env2.DB) {
            try {
              const res = await env2.DB.prepare("SELECT config_value FROM KDrama_config WHERE config_key = ?").bind("min_allowed_version").first("config_value");
              if (res) {
                minAllowedVersion = res;
              }
            } catch (dbErr) {
              console.error("D1 Config read failed:", dbErr.message);
            }
          }
          if (!minAllowedVersion && env2.VERSION_KV) {
            try {
              const raw = await env2.VERSION_KV.get("app_version_config");
              const versionConfig = raw ? JSON.parse(raw) : null;
              if (versionConfig) {
                minAllowedVersion = versionConfig.minimumAllowedVersion;
                updateUrl = versionConfig.updateUrl;
              }
            } catch (kvErr) {
              console.error("VERSION_KV read failed:", kvErr.message);
            }
          }
          globalThis.cachedMinVersion = minAllowedVersion || "0.1(testers)";
          globalThis.cachedUpdateUrl = updateUrl || "https://seoulentertainment.com/update";
          globalThis.cachedMinVersionExpiry = now + 5 * 60 * 1e3;
          minAllowedVersion = globalThis.cachedMinVersion;
          updateUrl = globalThis.cachedUpdateUrl;
        }
        if (clientVersion && minAllowedVersion) {
          const isTester = clientVersion.toLowerCase().includes("tester");
          const targetMinVersion = isTester ? "0.1" : "1";
          const isBlocked = compareVersions(clientVersion, targetMinVersion) < 0;
          if (isBlocked) {
            return jsonResponse({ status: "blocked", updateUrl }, 426);
          }
        }
      }
      let user = null;
      if (isSecured) {
        const authHeader = request.headers.get("Authorization");
        if (!authHeader || !authHeader.startsWith("Bearer ")) {
          return jsonResponse({ error: "Missing token" }, 401);
        }
        const token = authHeader.substring(7);
        user = await verifyFirebaseToken(token, env2);
        if (!user) {
          return jsonResponse({ error: "Invalid token" }, 401);
        }
      }
      switch (url.pathname) {
        case "/user/dashboard":
          return await handleDashboard(request, env2, ctx, user);
        case "/title/unlock":
          return await handleTitleUnlock(request, env2, ctx, user);
        case "/download/validate":
          return await handleDownloadValidate(request, env2, ctx, user);
        case "/user/check-username":
          return await handleCheckUsername(request, env2, ctx);
        case "/user/lookup-email":
          return await handleLookupEmail(request, env2, ctx);
        case "/user/register":
          return await handleRegister(request, env2, ctx, user);
        case "/user/search":
          return await handleUserSearch(request, env2, ctx, user);
        case "/user/info":
          return await handleUserInfo(request, env2, ctx, user);
        case "/user/block-toggle":
          return await handleBlockToggle(request, env2, ctx, user);
        case "/user/profile/update":
          return await handleProfileUpdate(request, env2, ctx, user);
        case "/user/profile/options":
          return await handleProfileOptions(request, env2, ctx, user);
        case "/user/unlock-history":
          return await handleUnlockHistory(request, env2, ctx, user);
        case "/user/watch-history/sync":
          return await handleWatchHistorySync(request, env2, ctx, user);
        case "/user/bookmarks/sync":
          return await handleBookmarksSync(request, env2, ctx, user);
        case "/upload/image":
          return await handleImageUpload(request, env2, ctx);
        case "/upload/video-target":
          return await handleGetVideoUploadTarget(request, env2, ctx, user);
        case "/upload/r2-proxy":
          return await handleR2ProxyUpload(request, env2, ctx);
        case "/user/follow-toggle":
          return await handleFollowToggle(request, env2, ctx, user);
        case "/user/followers":
          return await handleGetFollowers(request, env2, ctx, user);
        case "/user/following":
          return await handleGetFollowing(request, env2, ctx, user);
        case "/story/create":
          return await handleStoryCreate(request, env2, ctx, user);
        case "/story/active":
          return await handleGetActiveStories(request, env2, ctx, user);
        case "/story/delete":
          return await handleStoryDelete(request, env2, ctx, user);
        case "/post/create":
          return await handlePostCreate(request, env2, ctx, user);
        case "/reel/create":
          return await handleReelCreate(request, env2, ctx, user);
        case "/feed":
          return await handleFeedGet(request, env2, ctx, user);
        case "/like/toggle":
          return await handleLikeToggle(request, env2, ctx, user);
        case "/comment/create":
          return await handleCommentCreate(request, env2, ctx, user);
        case "/comment/get":
          return await handleGetComments(request, env2, ctx, user);
        case "/post/delete":
          return await handlePostDelete(request, env2, ctx, user);
        case "/comment/delete":
          return await handleCommentDelete(request, env2, ctx, user);
        case "/view/increment":
          return await handleIncrementView(request, env2, ctx, user);
        case "/watch-together/room/create":
          return await handleRoomCreate(request, env2, ctx, user);
        case "/watch-together/room/join":
          return await handleRoomJoin(request, env2, ctx, user);
        case "/watch-together/room/sync":
          return await handleSyncPlayback(request, env2, ctx, user);
        case "/watch-together/room/state":
          return await handleGetSyncState(request, env2, ctx, user);
        case "/crypto/public-key/upload":
          return await handleUploadPublicKey(request, env2, ctx, user);
        case "/crypto/public-key/get":
          return await handleGetPublicKey(request, env2, ctx, user);
        case "/message/send":
          return await handleSendMessage(request, env2, ctx, user);
        case "/message/conversations":
          return await handleGetConversations(request, env2, ctx, user);
        case "/message/get":
          return await handleGetMessages(request, env2, ctx, user);
        case "/message/edit":
          return await handleEditMessage(request, env2, ctx, user);
        case "/message/delete":
          return await handleDeleteMessage(request, env2, ctx, user);
        case "/message/delete-conversation":
          return await handleDeleteConversation(request, env2, ctx, user);
        case "/payment/checkout":
          return await handlePaymentCheckout(request, env2, ctx);
        case "/payment/callback":
          return await handlePaymentCallback(request, env2, ctx);
        case "/user/test-db":
          return new Response(JSON.stringify({
            message: "MongoDB connection layer has been removed. Awaiting D1 schema and migration configuration."
          }), {
            status: 200,
            headers: { "Content-Type": "application/json", "Access-Control-Allow-Origin": "*" }
          });
        case "/":
          return new Response(JSON.stringify({
            status: "healthy",
            message: "Seoul Entertainments API is running (Modular D1/R2 Migration Phase).",
            version: "2.0.0",
            timestamp: (/* @__PURE__ */ new Date()).toISOString()
          }), {
            status: 200,
            headers: { "Content-Type": "application/json", "Access-Control-Allow-Origin": "*" }
          });
        default:
          return new Response(JSON.stringify({ error: "Not found" }), {
            status: 404,
            headers: { "Content-Type": "application/json", "Access-Control-Allow-Origin": "*" }
          });
      }
    } catch (e) {
      console.error("Fetch exception:", e);
      const isDev = env2.DEV_MODE === "true";
      return new Response(JSON.stringify({
        error: isDev ? e.message || "Internal server error" : "Internal server error",
        stack: isDev ? e.stack || "" : void 0
      }), {
        status: 500,
        headers: { "Content-Type": "application/json", "Access-Control-Allow-Origin": "*" }
      });
    }
  }
};
export {
  worker_default as default
};
//# sourceMappingURL=worker.js.map

--9105d7576211ab048433d7d511b3aa89142dac3a790ae3ad496b620018aa--
