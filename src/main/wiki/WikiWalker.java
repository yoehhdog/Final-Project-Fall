package main.wiki;

import java.util.*;

/**
 * @author Eldrick Hsiu
 */
public class WikiWalker {

    private Map<String, Map<String, Integer>> siteMap;

    public WikiWalker() {
        siteMap = new HashMap<>();
    }

    /**
     * Adds an article with the given name to the site map and associates the
     * given linked articles found on the page. Duplicate links in that list are
     * ignored, as should an article's links to itself.
     * 
     * @param articleName
     *            The name of the page's article
     * @param articleLinks
     *            List of names for those articles linked on the page
     */
    public void addArticle(String articleName, List<String> articleLinks) {
        if (!siteMap.containsKey(articleName)) {
            siteMap.put(articleName, new HashMap<>());
        }

        Map<String, Integer> links = siteMap.get(articleName);

        for (int i = 0; i < articleLinks.size(); i++) {
            String link = articleLinks.get(i);
            if (!link.equals(articleName) && !links.containsKey(link)) {
                links.put(link, 0);
            }
        }
    }

    /**
     * Determines whether or not, based on the added articles with their links,
     * there is *some* sequence of links that could be followed to take the user
     * from the source article to the destination.
     * 
     * @param src
     *            The beginning article of the possible path
     * @param dest
     *            The end article along a possible path
     * @return boolean representing whether or not that path exists
     */
    public boolean hasPath(String src, String dest) {
        //false if either article does not exist
        if (!siteMap.containsKey(src)) {
            return false;
        }

        //tautologically true if src is equal to dest
        if (src.equals(dest)) {
            return true;
        }

        //BFS to find path
        Set<String> visited = new HashSet<>();
        Queue<String> queue = new LinkedList<>();

        queue.add(src);
        visited.add(src);

        while (!queue.isEmpty()) {
            String current = queue.poll();
            //checks if current article has links
            if (siteMap.containsKey(current)) {
                //convert keySet to List for indexing
                List<String> neighbors = new ArrayList<>(siteMap.get(current).keySet());

                for (int i = 0; i < neighbors.size(); i++) {
                    String neighbor = neighbors.get(i);

                    if (neighbor.equals(dest)) {
                        return true;
                    }

                    if (!visited.contains(neighbor)) {
                        visited.add(neighbor);
                        //adds to queue if neighbor exists in siteMap
                        if (siteMap.containsKey(neighbor)) {
                            queue.add(neighbor);
                        }
                    }
                }
            }
        }

        return false;
    }

    /**
     * Increments the click counts of each link along some trajectory. For
     * instance, a trajectory of ["A", "B", "C"] will increment the click count
     * of the "B" link on the "A" page, and the count of the "C" link on the "B"
     * page. Assume that all given trajectories are valid, meaning that a link
     * exists from page i to i+1 for each index i
     * 
     * @param traj
     *            A sequence of a user's page clicks; must be at least 2 article
     *            names in length
     */
    public void logTrajectory(List<String> traj) {
        //must have two elements or throws an exception
        if (traj.size() < 2) {
            throw new IllegalArgumentException();
        }

        //increments clicks for each pair
        for (int i = 0; i < traj.size() - 1; i++) {
            String src = traj.get(i);
            String dest = traj.get(i + 1);

            //Increment the clicked count
            Map<String, Integer> links = siteMap.get(src);
            links.put(dest, links.get(dest) + 1);
        }
    }

    /**
     * Returns the number of clickthroughs recorded from the src article to the
     * destination article. If the destination article is not a link directly
     * reachable from the src, returns -1.
     * 
     * @param src
     *            The article on which the clickthrough occurs.
     * @param dest
     *            The article requested by the clickthrough.
     * @throws IllegalArgumentException
     *             if src isn't in site map
     * @return The number of times the destination has been requested from the
     *         source.
     */
    public int clickthroughs(String src, String dest) {
        //if src article does not exist, throws exception
        if (!siteMap.containsKey(src)) {
            throw new IllegalArgumentException();
        }

        Map<String, Integer> links = siteMap.get(src);

        //returns -1 if dest is not directly linked from src
        if (!links.containsKey(dest)) {
            return -1;
        }

        return links.get(dest);
    }

    /**
     * Based on the pattern of clickthrough trajectories recorded by this
     * WikiWalker, returns the most likely trajectory of k clickthroughs
     * starting at (but not including in the output) the given src article.
     * Duplicates and cycles are possible outputs along a most likely trajectory. In
     * the event of a tie in max clickthrough "weight," this method will choose
     * the link earliest in the ascending alphabetic order of those tied.
     * 
     * @param src
     *            The starting article of the trajectory (which will not be
     *            included in the output)
     * @param k
     *            The maximum length of the desired trajectory (though may be
     *            shorter in the case that the trajectory ends with a terminal
     *            article).
     * @return A List containing the ordered article names of the most likely
     *         trajectory starting at src.
     */
    public List<String> mostLikelyTrajectory(String src, int k) {
        //if src article does not exist, throws exception
        if (!siteMap.containsKey(src)) {
            throw new IllegalArgumentException();
        }

        List<String> trajectory = new ArrayList<>();
        String current = src;

        for (int i = 0; i < k; i++) {
            //links from current article
            Map<String, Integer> links = siteMap.get(current);

            //trajectory ends if no links exist
            if (links.isEmpty()) {
                break;
            }

            //find links with most clicks
            List<String> sortedLinks = new ArrayList<>(links.keySet());
            //sort alphabetically to break ties
            Collections.sort(sortedLinks);

            String mostLikely = null;
            int maxClicks = -1;

            //iterates to find max clickthroughs
            for (int j = 0; j < sortedLinks.size(); j++) {
                String link = sortedLinks.get(j);
                int clicks = links.get(link);
                if (clicks > maxClicks) {
                    maxClicks = clicks;
                    mostLikely = link;
                }
            } 

            //adds mostLikely link to trajectory
            trajectory.add(mostLikely);
            current = mostLikely;

            //check if next article exists, if not then breaks
            if (!siteMap.containsKey(current)) {
                break;
            }
        }

        return trajectory;
    }

}
