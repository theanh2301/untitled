import argparse
import asyncio
import json
import math
import statistics
import time
from collections import Counter
from pathlib import Path

async def main(users, port, timeout):
    gate = asyncio.Event()
    active = 0
    peak = 0
    async def user():
        nonlocal active, peak
        await gate.wait()
        start = time.perf_counter()
        writer = None
        active += 1
        peak = max(peak, active)
        try:
            async with asyncio.timeout(timeout):
                reader, writer = await asyncio.open_connection("127.0.0.1", port)
                writer.write(b"GET /api/products?limit=20 HTTP/1.1\r\nHost: localhost\r\nConnection: close\r\n\r\n")
                await writer.drain()
                data = await reader.read()
                status = data.split(b" ", 2)[1].decode() if data.startswith(b"HTTP/") else "invalid_response"
        except Exception as exc:
            status = type(exc).__name__
        finally:
            active -= 1
            if writer:
                writer.close()
        return status, (time.perf_counter() - start) * 1000
    tasks = [asyncio.create_task(user()) for _ in range(users)]
    await asyncio.sleep(0)
    start = time.perf_counter()
    gate.set()
    results = await asyncio.gather(*tasks)
    elapsed = time.perf_counter() - start
    good = sorted(ms for status, ms in results if status == "200")
    def percentile(p):
        return round(good[max(0, math.ceil(p * len(good)) - 1)], 2) if good else None
    report = {"virtual_users": users, "requests_per_user": 1, "peak_client_in_flight": peak,
              "statuses": dict(Counter(status for status, _ in results)),
              "elapsed_seconds": round(elapsed, 3), "successful_rps": round(len(good)/elapsed, 2),
              "success_rate": round(len(good)/users*100, 2),
              "latency_ms_success": {"mean": round(statistics.mean(good), 2) if good else None,
                                     "p50": percentile(.5), "p95": percentile(.95), "p99": percentile(.99),
                                     "max": round(max(good), 2) if good else None}}
    print(json.dumps(report, indent=2))
    Path(__file__).with_name("last-result.json").write_text(json.dumps(report, indent=2), encoding="utf-8")

if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("--users", type=int, default=1000)
    parser.add_argument("--port", type=int, default=18983)
    parser.add_argument("--timeout", type=float, default=90)
    args = parser.parse_args()
    if not 1 <= args.users <= 1000:
        parser.error("users must be between 1 and 1000")
    asyncio.run(main(args.users, args.port, args.timeout))
