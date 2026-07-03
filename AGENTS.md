this app is the forked version of the cloudstream but with different updates and goals 
    -like we are optmizing for korean dramas and insta that will server to only korean content
    - we rearranged the many layouts and added the new features which on app level not extension level 
    - many extensions are from the third-party repositories means we can't change them because of the runtime updates 
    - means our own extension sometv where we can and will make chanage for it's working and better system 
    - and all the update and working makes us closer to the phase 1 finished 

so make sure that when i told you to make new changes or fix something then make sure that your changes are like this 
    - when you are going to make any changes then first read the 50 above and 50 below lines and then read then ref that your 
        changes that , that snippet you are going to change how many function or works rely on that current snippet and then while adding the new change makes sure that new changes makes the old system and new system both works reliably and doesn't break the chain 
    - don't mess up with the code 
    - and make sure that you are not going to break the code 
    - don't add any new features 
    - don't remove any features 
    - for now we are just fixing the bugs and some random ui things and glitches and also verifying that all the extensions are giving the search results or workings ones must like castel tv provider


Read the rules.md first 
also we have to make all the link dynamic means the current system of the extension has a main url make sure that it must be used alover the extension through the main url varibale not hardcoded and then if we have a domains.json at github added with link then if current main url or main link in the extension failed or return 404 after fallback doh try then it fetches the domain.json and look for it's link if the link is present in domain.json then it fetches it and then try with the new url if for any reason the link is not present in the domain.json then it won't crash or through any error it will just log it and remain in the org condition like not work then okay if for any reasons domain.json is not present or unreachable then too not issue just say domain.json is not accessable and use the current system we are making the domain.json as a last fallback for link fallback and domains chanages of the extension 
for an ideal case like when domain.json is present and it also contains with the link of the extension that is trying to fetch or failed with the current url then : 
    = once the current link gives 404 then try with doh(which is already implemented because on some isp some sites has been blocked ) then it will try to fetch the domain.json and then it will try to fetch the extension link who is fetching(like mplayer or allmovieland) and if it gets the latest links from the domain.json it will save in the cache of that extension only if that links works 

    = domain.json will resaide on git hub not in local and domain.json means for all the extension who uses a main url like allmovieland and other like watch32 , and more were the main url is the key to extensions work 

    = streamio fix should be like this:
        first fetch the cause like what is the cause of the problem 
        second make a plan with defined categories like 
            what is the problem
            what does it need to fix
            what does it takes in colleteral


alll these domain.json idea is second layer to fix extensions dynamically first is pluginmanager or i can plugins-auto updates that happens when app opens and fetching link happens after update make sure that and it will be vaild to all extension like swaping main url to work 

