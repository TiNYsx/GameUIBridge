# Wiki source

These pages are the GameUI Bridge wiki. They work on GitHub as they are (links between pages are wiki-style).

To publish them as the repository's GitHub Wiki (after the repo is on GitHub and the wiki has one page):

```
git clone https://github.com/<owner>/GameUIBridge.wiki.git
cp wiki/*.md GameUIBridge.wiki/      # except this README.md
cd GameUIBridge.wiki && git add . && git commit -m "Wiki" && git push
```
