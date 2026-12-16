#!/bin/bash
curl -s -o /dev/null --retry 10 --retry-connrefused --retry-delay 1 localhost:8080/bookmarks -H 'X-User-Id: warmup' || { echo "app not reachable on 8080"; exit 1; }
H='Content-Type: application/json'
code() { curl -s -o /dev/null -w "%{http_code}" "$@"; }

echo "create u1 (expect 201):        $(code -X POST localhost:8080/bookmarks -H 'X-User-Id: u1' -H "$H" -d '{"url":"https://example.com"}')"
echo "create u2 (expect 201):        $(code -X POST localhost:8080/bookmarks -H 'X-User-Id: u2' -H "$H" -d '{"url":"https://other.com"}')"
echo "repeat u1 (expect 200):        $(code -X POST localhost:8080/bookmarks -H 'X-User-Id: u1' -H "$H" -d '{"url":"https://example.com"}')"
echo "list u1 (expect 200):          $(code localhost:8080/bookmarks -H 'X-User-Id: u1')"
echo "get own (expect 200):          $(code localhost:8080/bookmarks/1 -H 'X-User-Id: u1')"
echo "get other's (expect 404):      $(code localhost:8080/bookmarks/1 -H 'X-User-Id: u2')"
echo "delete other's (expect 404):   $(code -X DELETE localhost:8080/bookmarks/1 -H 'X-User-Id: u2')"
echo "still exists (expect 200):     $(code localhost:8080/bookmarks/1 -H 'X-User-Id: u1')"
echo "delete own (expect 204):       $(code -X DELETE localhost:8080/bookmarks/1 -H 'X-User-Id: u1')"
echo "gone (expect 404):             $(code localhost:8080/bookmarks/1 -H 'X-User-Id: u1')"
LONG=$(printf 'a%.0s' {1..2001})
echo "2001-char url (expect 400):   $(code -X POST localhost:8080/bookmarks -H 'X-User-Id: u3' -H "$H" -d "{\"url\":\"https://x.com/$LONG\"}")"
echo "bad id (expect 400):           $(code localhost:8080/bookmarks/abc -H 'X-User-Id: u1')"