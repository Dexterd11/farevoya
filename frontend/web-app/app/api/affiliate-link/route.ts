import { NextRequest, NextResponse } from 'next/server';

export async function GET(request: NextRequest) {
  const searchParams = request.nextUrl.searchParams;
  const affiliateServiceUrl = process.env.AFFILIATE_SERVICE_BASE_URL ?? 'http://affiliate-service:8080';
  const response = await fetch(`${affiliateServiceUrl}/api/v1/affiliate/getLink?${searchParams.toString()}`, {
    cache: 'no-store'
  });

  if (!response.ok) {
    return NextResponse.json({ message: 'Affiliate link unavailable.' }, { status: response.status });
  }

  const payload = (await response.json()) as { url?: string };
  if (!payload.url) return NextResponse.json({ message: 'Affiliate link unavailable.' }, { status: 502 });

  return NextResponse.redirect(payload.url, 302);
}
